package com.mickymec.fashionv2.dto;

import lombok.Data;

import java.util.List;

@Data
public class FilterProductRequest {

    private String category;

    private String subCategory;

    private List<String> sizes;

    private List<String> colors;

    private List<String> brandNames;

    private Double minPrice;

    private Double maxPrice;
}