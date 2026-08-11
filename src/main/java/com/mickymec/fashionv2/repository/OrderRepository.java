package com.mickymec.fashionv2.repository;

import com.mickymec.fashionv2.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends MongoRepository<Order, String> {
    List<Order> findByUserIdOrderByCreatedAtDesc(String userId);

    Optional<Order> findBySessionId(String sessionId);

    Optional<Order> findByPaymentDetailsPaymentId(String paymentId);

    List<Order> findByProductDetailsVendorIdOrderByCreatedAtDesc(String vendorId);
}
