package org.liquidsoap.ini.service;

import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.customException.InvalidOrderStatusTransitionException;
import org.liquidsoap.ini.customException.OrderNotFoundException;
import org.liquidsoap.ini.dto.response.AdminOrderResponse;
import org.liquidsoap.ini.mapper.OrderMapper;
import org.liquidsoap.ini.model.Order;
import org.liquidsoap.ini.model.OrderStatus;
import org.liquidsoap.ini.model.OrderStatusHistory;

import org.liquidsoap.ini.model.Role;
import org.liquidsoap.ini.model.User;
import org.liquidsoap.ini.repository.OrderRepository;
import org.liquidsoap.ini.repository.OrderStatusHistoryRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class OrderCancellationService {

    private static final Set<OrderStatus> CANCELLABLE_FROM = Set.of(
            OrderStatus.CONFIRMED, OrderStatus.PROCESSING
    );

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public AdminOrderResponse cancel(UUID orderId, String reason, User authenticatedUser) {
        if (authenticatedUser.getRole() != Role.SUPER_ADMIN) {
            throw new AccessDeniedException("Only Super Admin may cancel an order");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        OrderStatus current = order.getOrderStatus();
        if (!CANCELLABLE_FROM.contains(current)) {
            throw new InvalidOrderStatusTransitionException(current, OrderStatus.CANCELLED);
        }

        historyRepository.save(OrderStatusHistory.builder()
                .order(order)
                .previousStatus(current)
                .newStatus(OrderStatus.CANCELLED)
                .changedByUserId(authenticatedUser.getId())
                .changedByRole(authenticatedUser.getRole())
                .reason(reason)
                .build());

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelledByUserId(authenticatedUser.getId());
        order.setCancelledByRole(authenticatedUser.getRole());
        order.setCancellationReason(reason);
        order.setCancelledAt(Instant.now());

        // paymentStatus is deliberately left untouched: cancellation is not a refund.

        return orderMapper.toAdminResponse(orderRepository.save(order));
    }
}
