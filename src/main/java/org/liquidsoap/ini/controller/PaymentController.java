package org.liquidsoap.ini.controller;

import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.model.PaymentStatus;
import org.liquidsoap.ini.model.User;
import org.liquidsoap.ini.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;


@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders/{orderId}/initiate")
    public ResponseEntity<Map<String, String>> initiate(
            @AuthenticationPrincipal User customer,
            @PathVariable UUID orderId
    ) {
        String callbackUrl = "https://inisparkle.example.com/payment/callback"; // adjust to the real frontend route
        String checkoutUrl = paymentService.initiatePayment(orderId, customer.getEmail(), callbackUrl);
        return ResponseEntity.ok(Map.of("checkoutUrl", checkoutUrl));
    }

    // For the frontend to call once the customer lands back on the
    // callback page — treated only as "check now", never as proof itself.
    @GetMapping("/verify/{reference}")
    public ResponseEntity<Map<String, String>> verify(@PathVariable String reference) {
        PaymentStatus status = paymentService.verifyAndFinalize(reference);
        return ResponseEntity.ok(Map.of("status", status.name()));
    }

    // Stanbic's server-to-server notification lands here, once their spec
    // defines the exact payload and signature scheme. This route needs
    // "/api/payments/webhook" added to SecurityConfig's permitAll() list —
    // signature verification (not present yet) is what replaces
    // authentication for this one endpoint once the spec is available.
    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@RequestParam String reference) {
        paymentService.verifyAndFinalize(reference);
        return ResponseEntity.ok().build();
    }
}