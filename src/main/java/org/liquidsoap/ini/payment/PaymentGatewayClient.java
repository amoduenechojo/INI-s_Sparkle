package org.liquidsoap.ini.payment;

public interface PaymentGatewayClient{
    PaymentInitializationResult initializePayment(PaymentInitializationRequest request);

    // PLACEHOLDER — the request/response field names below are illustrative,
    // not Stanbic IBTC's actual contract. Replace the body of this method
    // once you have their merchant integration guide; everything calling
    // into PaymentGatewayClient stays unchanged.
//    PaymentInitializationResult initiate(PaymentInitializationRequest request);

    PaymentVerificationResult verifyPayment(String paymentReference);
}
