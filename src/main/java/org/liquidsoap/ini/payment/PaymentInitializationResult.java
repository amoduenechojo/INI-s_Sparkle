package org.liquidsoap.ini.payment;

public record PaymentInitializationResult(
        String checkoutUrl,
        String gatewayTransactionReference) {
}
