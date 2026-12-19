package org.liquidsoap.ini.service;

import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.customException.InsufficientStockException;
import org.liquidsoap.ini.customException.InvalidCheckoutException;
import org.liquidsoap.ini.customException.OrderNotFoundException;
import org.liquidsoap.ini.customException.ProductNotFoundException;
import org.liquidsoap.ini.dto.request.CheckoutRequest;
import org.liquidsoap.ini.dto.request.OrderItemRequest;
import org.liquidsoap.ini.dto.response.OrderResponse;
import org.liquidsoap.ini.mapper.OrderMapper;
import org.liquidsoap.ini.model.*;
import org.liquidsoap.ini.repository.OrderRepository;
import org.liquidsoap.ini.repository.ProductRepository;
import org.liquidsoap.ini.util.OrderReferenceGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final OrderReferenceGenerator orderReferenceGenerator;
    private final DeliveryFeeCalculator deliveryFeeCalculator;

    @Transactional
    public OrderResponse checkout(User customer, CheckoutRequest request) {
        boolean isDelivery = request.methodOfDelivery() == MethodOfDelivery.DELIVERY;

        if (isDelivery && request.deliveryInfo() == null) {
            throw new InvalidCheckoutException("Delivery information is required when fulfillment method is DELIVERY");
        }

        Order order = Order.builder()
                .orderReference(orderReferenceGenerator.generate())
                .customer(customer)
                .fulfillmentMethod(request.methodOfDelivery())
                .deliveryInfo(isDelivery
                        ? DeliveryInfo.builder()
                          .address(request.deliveryInfo().address())
                          .city(request.deliveryInfo().city())
                          .state(request.deliveryInfo().state())
                          .contactPhone(request.deliveryInfo().contactPhone())
                          .build()
                        : null)
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findByIdAndDeletedFalse(itemRequest.productId())
                    .orElseThrow(() -> new ProductNotFoundException(itemRequest.productId()));

            if (!product.isAvailable()) {
                throw new InvalidCheckoutException(product.getName() + " is not currently available");
            }
            if (product.getStockQuantity() < itemRequest.quantity()) {
                throw new InsufficientStockException(
                        product.getName(), itemRequest.quantity(), product.getStockQuantity());
            }

            BigDecimal itemSubtotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity()));

            order.addItem(OrderItem.builder()
                    .product(product)
                    .productNameSnapshot(product.getName())
                    .unitPriceSnapshot(product.getPrice())
                    .quantity(itemRequest.quantity())
                    .subtotal(itemSubtotal)
                    .build());

            product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());
            productRepository.save(product);

            subtotal = subtotal.add(itemSubtotal);
        }

        BigDecimal deliveryFee = isDelivery
                ? deliveryFeeCalculator.calculate(
                request.deliveryInfo().city(), request.deliveryInfo().state(), subtotal)
                : BigDecimal.ZERO;

        order.setDeliveryFee(deliveryFee);
        order.setTotalAmount(subtotal.add(deliveryFee));

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> myOrders(User customer, Pageable pageable) {
        return orderRepository.findByCustomerId(customer.getId(), pageable)
                .map(orderMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse myOrderById(User customer, UUID orderId) {
        Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return orderMapper.toResponse(order);
    }
}