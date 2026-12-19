package org.liquidsoap.ini.mapper;

import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.config.PickupInfoProvider;
import org.liquidsoap.ini.dto.response.AdminOrderResponse;
import org.liquidsoap.ini.dto.response.DeliveryInfoResponse;
import org.liquidsoap.ini.dto.response.OrderItemResponse;
import org.liquidsoap.ini.dto.response.OrderResponse;
import org.liquidsoap.ini.model.MethodOfDelivery;
import org.liquidsoap.ini.model.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    public static final String APP_CURRENCY = "NGN";

    private final PickupInfoProvider pickupInfoProvider;

    public OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getOrderReference(),
                mapItems(order),
                order.getFulfillmentMethod(),
                mapDeliveryInfo(order),
                pickupInstructions(order),
                order.getDeliveryFee(),
                order.getTotalAmount(),
                APP_CURRENCY,
                order.getPaymentStatus(),
                order.getOrderStatus(),
                order.getCreatedAt()
        );
    }

    public AdminOrderResponse toAdminResponse(Order order) {
        var customer = order.getCustomer();

        return new AdminOrderResponse(
                order.getId(),
                order.getOrderReference(),
                customer.getId(),
                customer.getFirstName() + " " + customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                mapItems(order),
                order.getFulfillmentMethod(),
                mapDeliveryInfo(order),
                pickupInstructions(order),
                order.getDeliveryFee(),
                order.getTotalAmount(),
                APP_CURRENCY,
                order.getPaymentStatus(),
                order.getOrderStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private List<OrderItemResponse> mapItems(Order order) {
        return order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProductNameSnapshot(),
                        item.getUnitPriceSnapshot(),
                        item.getQuantity(),
                        item.getSubtotal()
                ))
                .toList();
    }

    private DeliveryInfoResponse mapDeliveryInfo(Order order) {
        if (order.getDeliveryInfo() == null) {
            return null;
        }
        return new DeliveryInfoResponse(
                order.getDeliveryInfo().getAddress(),
                order.getDeliveryInfo().getCity(),
                order.getDeliveryInfo().getState(),
                order.getDeliveryInfo().getContactPhone()
        );
    }

    private String pickupInstructions(Order order) {
        return order.getFulfillmentMethod() == MethodOfDelivery.PICKUP
                ? pickupInfoProvider.getInstructions()
                : null;
    }
}