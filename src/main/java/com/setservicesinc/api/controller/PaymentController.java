package com.setservicesinc.api.controller;

import com.setservicesinc.api.model.User;
import com.setservicesinc.api.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Create a Stripe Checkout session for an invoice.
     * Returns { "checkoutUrl": "https://checkout.stripe.com/..." }
     */
    @PostMapping("/checkout/{invoiceId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
    public ResponseEntity<Map<String, String>> createCheckout(
            @PathVariable Long invoiceId,
            @AuthenticationPrincipal User user) {
        String checkoutUrl = paymentService.createCheckoutSession(invoiceId, user);
        return ResponseEntity.ok(Map.of("checkoutUrl", checkoutUrl));
    }

    /**
     * Stripe webhook endpoint.
     * Must be unauthenticated — Stripe calls this directly.
     */
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        paymentService.handleWebhookEvent(payload, sigHeader);
        return ResponseEntity.ok("ok");
    }
}
