package com.mickymec.fashionv2.dto.payment;

import lombok.Data;

import java.util.List;

@Data
public class StripeCheckoutRequest {

    private List<CheckoutProduct> products;
}