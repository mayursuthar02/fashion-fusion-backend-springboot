package com.mickymec.fashionv2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderProduct {

    private String productId;

    private String vendorId;

    private String name;

    private Double price;

    private Integer quantity;

    private List<String> image;

    private String size;

    private String color;

    private String discount;

    private String brandName;
}