package com.mickymec.fashionv2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddToCartRequest {

    @NotBlank(message = "ProductId is required")
    private String productId;

    @NotBlank(message = "Size is required")
    private String size;
}