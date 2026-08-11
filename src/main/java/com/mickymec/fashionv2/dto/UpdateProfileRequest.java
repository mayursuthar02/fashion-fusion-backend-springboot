package com.mickymec.fashionv2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    private String fullName;
    private String businessName;
    private String brandName;
    private String email;
//    private String profilePic;
    private String address;
    private String phone;
}

