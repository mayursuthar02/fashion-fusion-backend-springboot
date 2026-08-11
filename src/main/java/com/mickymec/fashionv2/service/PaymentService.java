package com.mickymec.fashionv2.service;

import com.mickymec.fashionv2.dto.payment.CheckoutProduct;
import com.mickymec.fashionv2.dto.payment.StripeCheckoutRequest;
import com.mickymec.fashionv2.model.*;
import com.mickymec.fashionv2.model.Address;
import com.mickymec.fashionv2.repository.OrderRepository;
import com.mickymec.fashionv2.repository.UserRepository;

import com.mongodb.DuplicateKeyException;
import com.stripe.model.*;
import com.stripe.model.Product;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionListLineItemsParams;
import com.stripe.param.checkout.SessionRetrieveParams;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Value("${frontend.url}")
    private String frontendUrl;

    // ✅ Prevents the same sessionId from being processed twice at the same time
    private final ConcurrentHashMap<String, ReentrantLock> sessionLocks = new ConcurrentHashMap<>();

    // ═══════════════════════════════════════════
    // CREATE CHECKOUT SESSION
    // ═══════════════════════════════════════════
    public String createCheckoutSession(StripeCheckoutRequest request) throws Exception {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        List<SessionCreateParams.LineItem> lineItems = new ArrayList<>();

        for (CheckoutProduct product : request.getProducts()) {

            Double originalPrice = product.getPrice();
            Integer discount = product.getDiscount();

            double discountedPrice = originalPrice - (originalPrice * discount / 100.0);
            long unitAmount = Math.round(discountedPrice * 100);

            SessionCreateParams.LineItem lineItem =
                    SessionCreateParams.LineItem.builder()
                            .setQuantity(Long.valueOf(product.getQuantity()))
                            .setPriceData(
                                    SessionCreateParams.LineItem.PriceData.builder()
                                            .setCurrency("inr")
                                            .setUnitAmount(unitAmount)
                                            .setProductData(
                                                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                            .setName(product.getName())
                                                            .addImage(product.getImages().get(0))
                                                            .putMetadata("productId", product.getProductId())
                                                            .putMetadata("vendorId", product.getVendorId())
                                                            .putMetadata("size", product.getSize())
                                                            .putMetadata("color", product.getColor())
                                                            .putMetadata("discount", String.valueOf(product.getDiscount()))
                                                            .putMetadata("brandName", product.getBrandName())
                                                            .build()
                                            )
                                            .build()
                            )
                            .build();

            lineItems.add(lineItem);
//            System.out.println("Image URL: " + product.getImages().get(0));
//            System.out.println("Unit amount: " + unitAmount);
        }


        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .setBillingAddressCollection(SessionCreateParams.BillingAddressCollection.REQUIRED)
                .setCustomerEmail(currentUser.getEmail())
                .putMetadata("userId", currentUser.getId())
                .setSuccessUrl(frontendUrl + "/order/success?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(frontendUrl + "/order/cancelled")
                .setShippingAddressCollection(SessionCreateParams.ShippingAddressCollection.builder()
                        .addAllowedCountry(SessionCreateParams.ShippingAddressCollection.AllowedCountry.IN)
                        .build())
                .addAllLineItem(lineItems)
                .build();

        Session session = Session.create(params);

        System.out.println("Session ID: " + session.getId());
        System.out.println("Session URL: " + session.getUrl());

        return session.getId();
    }

    // ═══════════════════════════════════════════
    // WEBHOOK ENTRY POINT — only checkout.session.completed
    // ═══════════════════════════════════════════
    public void handleWebhook(Event event) {
        try {
            if ("checkout.session.completed".equals(event.getType())) {
                handleCheckoutCompleted(event);
            } else {
                System.out.println("Ignored event: " + event.getType());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ═══════════════════════════════════════════
    // CHECKOUT COMPLETED — single source of truth,
    // creates order with ALL fields in one shot
    // ═══════════════════════════════════════════
    private void handleCheckoutCompleted(Event event) throws Exception {
        System.out.println("Webhook Event ID = " + event.getId());

        // Step 1: Get session ID
        String sessionId = extractSessionId(event);
        if (sessionId == null) {
            System.out.println("Could not extract session ID, skipping");
            return;
        }
        System.out.println("Step 1 Completed — sessionId = " + sessionId);

        // ✅ Lock this sessionId so duplicate webhook calls can't race each other
        ReentrantLock lock = sessionLocks.computeIfAbsent(sessionId, k -> new ReentrantLock());
        lock.lock();

        try {
            // Step 2: Skip if order already exists (duplicate webhook protection)
            if (orderRepository.findBySessionId(sessionId).isPresent()) {
                System.out.println("Order already exists, skipping.");
                return;
            }
            System.out.println("Step 2 Completed");

            // Step 3: Retrieve FULL session — expand payment_intent + charge
            Session fullSession = Session.retrieve(
                    sessionId,
                    SessionRetrieveParams.builder()
                            .addExpand("payment_intent")
                            .addExpand("payment_intent.latest_charge")
                            .build(),
                    null
            );
            System.out.println("Step 3 Completed");

            // Step 4: Get line items (products)
            List<OrderProduct> products = getLineItems(
                    fullSession.listLineItems(SessionListLineItemsParams.builder().build())
            );
            System.out.println("Step 4 Completed");

            // Step 5: Extract card + receipt + billing from charge
            String receiptUrl = "";
            String brand = "";
            String last4 = "";
            BillingDetails billingDetails = null;

            PaymentIntent pi = fullSession.getPaymentIntentObject();

            if (pi != null && pi.getLatestCharge() != null) {
                // ✅ Always fetch charge fresh — guarantees complete data
                Charge charge = Charge.retrieve(pi.getLatestCharge());

                receiptUrl = charge.getReceiptUrl() != null ? charge.getReceiptUrl() : "";

                if (charge.getPaymentMethodDetails() != null
                        && charge.getPaymentMethodDetails().getCard() != null) {
                    brand = charge.getPaymentMethodDetails().getCard().getBrand();
                    last4 = charge.getPaymentMethodDetails().getCard().getLast4();
                }

                if (charge.getBillingDetails() != null) {
                    Charge.BillingDetails stripeBilling = charge.getBillingDetails();
                    Address address = null;

                    if (stripeBilling.getAddress() != null) {
                        address = Address.builder()
                                .city(stripeBilling.getAddress().getCity())
                                .country(stripeBilling.getAddress().getCountry())
                                .line1(stripeBilling.getAddress().getLine1())
                                .line2(stripeBilling.getAddress().getLine2())
                                .postalCode(stripeBilling.getAddress().getPostalCode())
                                .state(stripeBilling.getAddress().getState())
                                .build();
                    }

                    billingDetails = BillingDetails.builder()
                            .address(address)
                            .build();
                }
            }
            System.out.println("Step 5 Completed");

            // Step 6: Build the order
            String userId = fullSession.getMetadata().get("userId");

            Order order = Order.builder()
                    .productDetails(products)
                    .email(fullSession.getCustomerEmail())
                    .userId(userId)
                    .paymentDetails(
                            PaymentDetails.builder()
                                    .paymentId(fullSession.getPaymentIntent())
                                    .paymentMethodType(fullSession.getPaymentMethodTypes())
                                    .paymentStatus(fullSession.getPaymentStatus())
                                    .brand(brand)
                                    .last4Digit(last4)
                                    .build()
                    )
                    .totalAmount(fullSession.getAmountTotal() / 100.0)
                    .sessionId(fullSession.getId())
                    .receiptUrl(receiptUrl)
                    .billingDetails(billingDetails)
                    .status("pending")
                    .build();

            System.out.println("Step 6 Completed");
            System.out.println("order=======>" + order);

            // Step 7: Save — protected by DB unique index as final safety net
            try {
                orderRepository.save(order);
                System.out.println("✅ Order Created: " + order.getId());
            } catch (DuplicateKeyException e) {
                System.out.println("Duplicate order blocked by unique index for session " + sessionId);
            }

        } finally {
            lock.unlock();
            sessionLocks.remove(sessionId);
        }
    }

    // ═══════════════════════════════════════════
    // HELPER — extract sessionId (handles API version mismatch)
    // ═══════════════════════════════════════════
    private String extractSessionId(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);

        if (stripeObject != null) {
            return ((Session) stripeObject).getId();
        }

        String raw = event.getDataObjectDeserializer().getRawJson();
        if (raw == null) return null;

        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*\"(cs_[^\"]+)\"").matcher(raw);
        if (matcher.find()) {
            System.out.println("Used raw JSON fallback, sessionId = " + matcher.group(1));
            return matcher.group(1);
        }
        return null;
    }

    // ═══════════════════════════════════════════
    // HELPER — extract products from line items
    // ═══════════════════════════════════════════
    private List<OrderProduct> getLineItems(StripeCollection<LineItem> lineItems) throws Exception {
        List<OrderProduct> products = new ArrayList<>();

        for (LineItem item : lineItems.getData()) {
            Product stripeProduct = Product.retrieve(item.getPrice().getProduct());
            products.add(
                    OrderProduct.builder()
                            .productId(stripeProduct.getMetadata().get("productId"))
                            .vendorId(stripeProduct.getMetadata().get("vendorId"))
                            .name(stripeProduct.getName())
                            .price(item.getPrice().getUnitAmount() / 100.0)
                            .quantity(item.getQuantity().intValue())
                            .image(stripeProduct.getImages())
                            .size(stripeProduct.getMetadata().get("size"))
                            .color(stripeProduct.getMetadata().get("color"))
                            .discount(stripeProduct.getMetadata().get("discount"))
                            .brandName(stripeProduct.getMetadata().get("brandName"))
                            .build()
            );
        }
        return products;
    }
}