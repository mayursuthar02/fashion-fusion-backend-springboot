package com.mickymec.fashionv2.repository;

import com.mickymec.fashionv2.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends MongoRepository<Product,String> {
//    List<Product> findByName(String name);
    List<Product> findByNameIgnoreCase(String name);

    List<Product> findByVendorIdOrderByCreatedAtDesc(String vendorId);

    Optional<Product> findByIdAndVendorId(String id, String vendorId);
}
