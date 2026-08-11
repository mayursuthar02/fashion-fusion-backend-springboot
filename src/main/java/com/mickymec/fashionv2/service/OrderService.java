package com.mickymec.fashionv2.service;

import com.mickymec.fashionv2.dto.UpdateOrderStatusRequest;
import com.mickymec.fashionv2.model.Order;
import com.mickymec.fashionv2.model.User;
import com.mickymec.fashionv2.repository.OrderRepository;
import com.mickymec.fashionv2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public List<Map<String, Object>> getVendorOrders() {

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String vendorId = currentUser.getId();

        List<Order> orders = orderRepository.findAll();

        List<Map<String, Object>> result = new ArrayList<>();

        for (Order order : orders) {

            boolean hasVendorProduct = order.getProductDetails()
                    .stream()
                    .anyMatch(product -> vendorId.equals(product.getVendorId()));

            if (!hasVendorProduct) {
                continue;
            }

            User user = userRepository.findById(order.getUserId()).orElse(null);

            Map<String, Object> response = new HashMap<>();

            response.put("id", order.getId());
            response.put("productDetails", order.getProductDetails());
            response.put("email", order.getEmail());
            response.put("userId", order.getUserId());
            response.put("userDetails", user);
            response.put("paymentDetails", order.getPaymentDetails());
            response.put("status", order.getStatus());
            response.put("totalAmount", order.getTotalAmount());
            response.put("receiptUrl", order.getReceiptUrl());
            response.put("sessionId", order.getSessionId());
            response.put("billingDetails", order.getBillingDetails());
            response.put("createdAt", order.getCreatedAt());
            response.put("updatedAt", order.getUpdatedAt());
            result.add(response);
        }

        result.sort(Comparator.comparing(map -> (Instant) map.get("createdAt"), Comparator.reverseOrder()));

        return result;
    }

    public List<Order> getOrders() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = currentUser.getId();

        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Order getOrderById(String orderId) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        return order;
    }


    public Order getOrdersBySessionId(String sessionId) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Order order = orderRepository.findBySessionId(sessionId).orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        return order;
    }

    public Map<String, Object> getVendorOrderById(String orderId) {

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String vendorId = currentUser.getId();

        Order order = orderRepository.findById(orderId).orElseThrow(() ->new RuntimeException("Order not found"));

        boolean hasVendorProduct = order.getProductDetails().stream().anyMatch(product -> vendorId.equals(product.getVendorId()));
        if (!hasVendorProduct) {
            throw new RuntimeException("Unauthorized");
        }

        User customer = userRepository.findById(order.getUserId()).orElse(null);

        Map<String, Object> response = new HashMap<>();

        response.put("id", order.getId());
        response.put("productDetails", order.getProductDetails());
        response.put("email", order.getEmail());
        response.put("userId", order.getUserId());
        response.put("userDetails", customer);
        response.put("paymentDetails", order.getPaymentDetails());
        response.put("status", order.getStatus());
        response.put("totalAmount", order.getTotalAmount());
        response.put("receiptUrl", order.getReceiptUrl());
        response.put("sessionId", order.getSessionId());
        response.put("billingDetails", order.getBillingDetails());
        response.put("createdAt", order.getCreatedAt());
        response.put("updatedAt", order.getUpdatedAt());

        return response;
    }


    public Order updateOrderStatus(String orderId,UpdateOrderStatusRequest request) {

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String vendorId = currentUser.getId();

        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        boolean hasVendorProduct = order.getProductDetails().stream().anyMatch(product -> vendorId.equals(product.getVendorId()));

        if (!hasVendorProduct) {
            throw new RuntimeException("Unauthorized");
        }

        order.setStatus(request.getStatus());

        return orderRepository.save(order);
    }
}
