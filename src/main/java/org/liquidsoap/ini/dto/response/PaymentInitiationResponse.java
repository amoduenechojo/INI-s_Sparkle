package org.liquidsoap.ini.dto.response;

public record PaymentInitiationResponse(   String checkoutUrl,
                                          String providerTransactionId) {
}
