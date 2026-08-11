package com.mickymec.fashionv2.dto;

import lombok.Data;

import java.util.List;

@Data
public class CreateProductRequest {

    private String name;

    private String brandName;

    private String description;

    private Double price;

    private String category;

    private String subCategory;

    private List<String> sizes;

    private String color;

    private String material;

    private List<String> images;

    private Integer stock;

    private Integer discount;
}

