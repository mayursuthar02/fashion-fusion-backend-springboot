package com.mickymec.fashionv2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WishlistRequest {

    @NotBlank(message = "ProductId is required")
    private String productId;
}