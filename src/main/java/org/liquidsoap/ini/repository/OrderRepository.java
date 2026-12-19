package org.liquidsoap.ini.repository;

import org.liquidsoap.ini.model.Order;
import org.liquidsoap.ini.model.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Page<Order> findByCustomerId(UUID customerId, Pageable pageable);
    Optional<Order> findByIdAndCustomerId(UUID id, UUID customerId);
    Page<Order> findByPaymentStatus(PaymentStatus paymentStatus, Pageable pageable);
}
