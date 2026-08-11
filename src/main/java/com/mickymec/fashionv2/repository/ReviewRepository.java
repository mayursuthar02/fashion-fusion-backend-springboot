package com.mickymec.fashionv2.repository;

import com.mickymec.fashionv2.model.Review;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends MongoRepository<Review,String> {
    List<Review> findByProductIdOrderByCreatedAtDesc(String productId);

    List<Review> findByVendorIdOrderByCreatedAtDesc(String vendorId);
}

