package com.mickymec.fashionv2.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDetails {

    private String paymentId;

    @JsonProperty("payment_method_type")
    private List<String> paymentMethodType;

    @JsonProperty("payment_status")
    private String paymentStatus;

    private String brand;

    private String last4Digit;
}