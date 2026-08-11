package com.mickymec.fashionv2.model;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    private String id;

    private String name;

    private String brandName;

    @Builder.Default
    private String description = "";

    private Double price;

    private String category;

    private String subCategory;

    @Builder.Default
    private List<String> sizes = new ArrayList<>();

    private String color;

    private String material;

    @Builder.Default
    private List<String> images = new ArrayList<>();

    private Integer stock;

    @Builder.Default
    private List<String> reviews = new ArrayList<>();  //Ref Pending

    private String vendorId;

    @Builder.Default
    private Integer discount = 0;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}