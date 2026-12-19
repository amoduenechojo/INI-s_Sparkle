package org.liquidsoap.ini.dto.response;

import org.liquidsoap.ini.model.MethodOfDelivery;
import org.liquidsoap.ini.model.OrderStatus;
import org.liquidsoap.ini.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AdminOrderResponse(
        UUID id,
        String orderReference,
        UUID customerId,
        String customerName,
        String customerEmail,
        String customerPhone,
        List<OrderItemResponse> items,
        MethodOfDelivery fulfillmentMethod,
        DeliveryInfoResponse deliveryInfo,
        String pickupInstructions,
        BigDecimal deliveryFee,
        BigDecimal totalAmount,
        String currency,
        PaymentStatus paymentStatus,
        OrderStatus orderStatus,
        Instant createdAt,
        Instant updatedAt
) {}