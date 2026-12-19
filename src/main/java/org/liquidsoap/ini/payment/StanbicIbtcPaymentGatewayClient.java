package org.liquidsoap.ini.payment;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class StanbicIbtcPaymentGatewayClient implements PaymentGatewayClient {

    private final RestClient restClient;

    @Value("${app.payment.stanbic.base-url}")
    private String baseUrl;

    @Value("${app.payment.stanbic.merchant-id}")
    private String merchantId;

    @Value("${app.payment.stanbic.api-key}")
    private String apiKey;

    @Override
    public PaymentInitializationResult initializePayment(PaymentInitializationRequest request) {
        throw new UnsupportedOperationException(
                "Pending Stanbic IBTC's official payment-initialization API specification " +
                        "for the merchant's provisioned product."
        );
    }

    @Override
    public PaymentVerificationResult verifyPayment(String paymentReference) {
        throw new UnsupportedOperationException(
                "Pending Stanbic IBTC's official payment-verification API specification " +
                        "for the merchant's provisioned product."
        );
    }

}
