package com.mickymec.fashionv2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class FilterPropertiesResponse {
    private List<String> sizes;
    private List<String> colors;
    private List<String> brandNames;
}