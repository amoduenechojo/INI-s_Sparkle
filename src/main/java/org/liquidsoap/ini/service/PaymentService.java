package org.liquidsoap.ini.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.liquidsoap.ini.customException.OrderNotFoundException;
import org.liquidsoap.ini.customException.OrderNotPayableException;
import org.liquidsoap.ini.customException.PaymentNotFoundException;


import org.liquidsoap.ini.model.Order;
import org.liquidsoap.ini.model.OrderStatus;
import org.liquidsoap.ini.model.Payment;
import org.liquidsoap.ini.model.PaymentStatus;
import org.liquidsoap.ini.payment.*;
import org.liquidsoap.ini.repository.OrderRepository;
import org.liquidsoap.ini.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {


    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayClient gatewayClient;
    private final PaymentReferenceGenerator referenceGenerator;

    @Transactional
    public String initiatePayment(UUID orderId, String customerEmail, String callbackUrl) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (order.getOrderStatus() != OrderStatus.PENDING || order.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new OrderNotPayableException(orderId, order.getOrderStatus().name());
        }

        // Idempotent at initiation too: reuse an existing PENDING payment's
        // reference and checkout URL rather than minting a second payment
        // record if the customer re-opens checkout for the same order.
        Payment existing = paymentRepository.findByOrderId(orderId).orElse(null);
        if (existing != null && existing.getStatus() == PaymentStatus.PENDING) {
            log.info("Reusing existing pending payment {} for order {}", existing.getPaymentReference(), orderId);
        }

        String reference = existing != null ? existing.getPaymentReference() : referenceGenerator.generate();

        PaymentInitializationResult result = gatewayClient.initializePayment(
                new PaymentInitializationRequest(
                        reference,
                        order.getTotalAmount(),
                        "NGN",
                        customerEmail,
                        callbackUrl
                )
        );

        Payment payment = existing != null ? existing : Payment.builder()
                                                        .order(order)
                                                        .paymentReference(reference)
                                                        .amount(order.getTotalAmount())
                                                        .currency("NGN")
                                                        .status(PaymentStatus.PENDING)
                                                        .build();
        payment.setGatewayTransactionReference(result.gatewayTransactionReference());
        paymentRepository.save(payment);

        return result.checkoutUrl();
    }

    // Called from both the webhook and a frontend "check my payment status"
    // call after redirect. Idempotent: a payment already resolved to PAID,
    // FAILED, or CANCELLED is never re-processed, so duplicate deliveries
    // or repeated frontend polling can never double-confirm an order.
    @Transactional
    public PaymentStatus verifyAndFinalize(String paymentReference) {
        Payment payment = paymentRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() -> new PaymentNotFoundException(paymentReference));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            log.info("Payment {} already resolved as {} — skipping re-processing", paymentReference, payment.getStatus());
            return payment.getStatus();
        }

        PaymentVerificationResult verification = gatewayClient.verifyPayment(paymentReference);

        if (!verification.successful()) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            Order order = payment.getOrder();
            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);

            log.warn("Payment {} reported unsuccessful by gateway, raw status: {}", paymentReference, verification.rawStatus());
            return PaymentStatus.FAILED;
        }

        // Cross-check what the gateway actually confirms against what we
        // expected — a "successful" flag alone isn't enough per the spec.
        boolean amountMatches = verification.verifiedAmount() != null
                && verification.verifiedAmount().compareTo(payment.getAmount()) == 0;
        boolean currencyMatches = payment.getCurrency().equalsIgnoreCase(verification.verifiedCurrency());

        if (!amountMatches || !currencyMatches) {
            log.error("Payment {} verification mismatch — expected {} {}, gateway confirmed {} {}",
                    paymentReference, payment.getAmount(), payment.getCurrency(),
                    verification.verifiedAmount(), verification.verifiedCurrency());
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            Order order = payment.getOrder();
            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);
            return PaymentStatus.FAILED;
        }

        payment.setStatus(PaymentStatus.PAID);
        payment.setGatewayTransactionReference(verification.gatewayTransactionReference());
        payment.setPaidAt(Instant.now());
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        log.info("Payment {} confirmed for order {}", paymentReference, order.getId());
        return PaymentStatus.PAID;
    }
}
