package com.mickymec.fashionv2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {

    private String city;

    private String country;

    private String line1;

    private String line2;

    private String postalCode;

    private String state;
}
