package org.liquidsoap.ini.repository;

import org.liquidsoap.ini.model.MethodOfDelivery;
import org.liquidsoap.ini.model.Order;
import org.liquidsoap.ini.model.OrderStatus;
import org.liquidsoap.ini.model.PaymentStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public class OrderSpecifications {

    private OrderSpecifications() {}

    public static Specification<Order> withFilters(
            OrderStatus orderStatus, PaymentStatus paymentStatus,
            MethodOfDelivery methodOfDelivery, Instant from, Instant to
    ) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (orderStatus != null) predicates = cb.and(predicates, cb.equal(root.get("orderStatus"), orderStatus));
            if (paymentStatus != null) predicates = cb.and(predicates, cb.equal(root.get("paymentStatus"), paymentStatus));
            if (methodOfDelivery != null) predicates = cb.and(predicates, cb.equal(root.get("fulfillmentMethod"), methodOfDelivery));
            if (from != null) predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            if (to != null) predicates = cb.and(predicates, cb.lessThanOrEqualTo(root.get("createdAt"), to));
            return predicates;
        };
    }
}
