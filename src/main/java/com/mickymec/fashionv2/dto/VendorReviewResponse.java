package com.mickymec.fashionv2.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorReviewResponse {

    private String reviewId;

    // User
    private String userId;
    private String fullName;
    private String businessName;
    private String profilePic;

    // Product
    private String productId;
    private String productName;
    private String category;
    private String subCategory;
    private List<String> images;

    // Review
    private Integer rating;
    private String text;
    private Instant createdAt;
}
