package com.mickymec.fashionv2.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    private String cartId;

    private String productId;

    private String name;

    private String brandName;

    private String category;

    private String subCategory;

    private String color;

    private List<String> images;

    private Double price;

    private Integer discount;

    private String vendorId;

    private String size;

    private Integer quantity;
}
