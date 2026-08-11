package com.mickymec.fashionv2.dto;

import lombok.*;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewResponse {
    private String id;

    private String userId;

    private String fullName;

    private String businessName;

    private String profilePic;

    private Integer rating;

    private String text;

    private Instant createdAt;

}
