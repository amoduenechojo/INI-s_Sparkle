package org.liquidsoap.ini.payment;

import java.math.BigDecimal;

public record PaymentInitializationRequest(
        String paymentReference,
        BigDecimal amount,
        String currency,
        String customerEmail,
        String callbackUrl
) {


}
