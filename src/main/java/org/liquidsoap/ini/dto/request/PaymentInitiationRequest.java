package org.liquidsoap.ini.dto.request;

import java.math.BigDecimal;

public record PaymentInitiationRequest(String reference,
                                       BigDecimal amount,
                                       String currency,
                                       String customerEmail,
                                       String callbackUrl) {
}
