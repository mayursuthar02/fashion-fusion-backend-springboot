package com.mickymec.fashionv2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeleteCartRequest {

    @NotBlank(message = "CartId is required")
    private String cartId;
}