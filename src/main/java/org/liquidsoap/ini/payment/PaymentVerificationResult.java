package org.liquidsoap.ini.payment;

import java.math.BigDecimal;

public record PaymentVerificationResult(
        boolean successful,
        String gatewayTransactionReference,
        BigDecimal verifiedAmount,
        String verifiedCurrency,
        String rawStatus
) {
}
