package com.mickymec.fashionv2.repository;

import com.mickymec.fashionv2.model.Cart;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends MongoRepository<Cart, String> {

    Optional<Cart> findByProductIdAndUserIdAndSize(String productId, String userId, String size);

    List<Cart> findByUserIdOrderByCreatedAtDesc(String userId);

    long deleteByUserId(String userId);
}