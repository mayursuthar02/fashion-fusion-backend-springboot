package com.mickymec.fashionv2.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class LoginResponse {

    private String id;

    private String fullName;

    private String businessName;

    private String brandName;

    private String email;

    private boolean isBusinessAccount;

    private String profilePic;

    private String address;

    private String phone;

    private List<String> wishlist;
}