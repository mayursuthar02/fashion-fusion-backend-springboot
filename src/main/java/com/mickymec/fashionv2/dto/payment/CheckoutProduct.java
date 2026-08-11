package com.mickymec.fashionv2.dto.payment;

import lombok.Data;

import java.util.List;

@Data
public class CheckoutProduct {

    private String cartId;

    private Integer quantity;

    private String size;

    private String productId;

    private String name;

    private Double price;

    private Integer discount;

    private String vendorId;

    private List<String> images;

    private String color;

    private String brandName;
}
