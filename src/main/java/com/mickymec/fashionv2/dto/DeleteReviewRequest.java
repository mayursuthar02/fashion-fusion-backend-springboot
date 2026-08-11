package com.mickymec.fashionv2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeleteReviewRequest {

    @NotBlank(message = "ReviewId is required")
    private String reviewId;

    @NotBlank(message = "ProductId is required")
    private String productId;
}