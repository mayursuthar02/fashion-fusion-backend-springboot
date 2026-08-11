package com.mickymec.fashionv2.controller;

import com.mickymec.fashionv2.dto.payment.StripeCheckoutRequest;
import com.mickymec.fashionv2.service.PaymentService;
import com.stripe.net.Webhook;
import jakarta.servlet.http.HttpServletRequest;
import com.stripe.model.Event;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    @PostMapping("/stripe/checkout")
    public ResponseEntity<?> stripeCheckout(@RequestBody StripeCheckoutRequest request) throws Exception {
        String sessionId =paymentService.createCheckoutSession(request);
        return ResponseEntity.ok(Map.of("id",sessionId)
        );
    }


    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            HttpServletRequest request
    ) throws Exception {
        String sigHeader = request.getHeader("Stripe-Signature");
        Event event;

        try {
//            System.out.println("Webhook Secret: " + endpointSecret);
//            System.out.println("Signature: " + sigHeader);
            event = Webhook.constructEvent(
                    payload,
                    sigHeader,
                    endpointSecret
            );
//            System.out.println("Webhook verified!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Invalid signature");
        }

        paymentService.handleWebhook(event);

        return ResponseEntity.ok("Received");
    }
}
