package org.liquidsoap.ini.repository;

import org.liquidsoap.ini.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;


public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByPaymentReference(String paymentReference);
    Optional<Payment> findByOrderId(UUID orderId);
    boolean existsByGatewayTransactionReference(String gatewayTransactionReference);
}
