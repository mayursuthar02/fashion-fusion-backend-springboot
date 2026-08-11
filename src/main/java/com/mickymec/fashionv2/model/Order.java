package com.mickymec.fashionv2.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.time.Instant;
import java.util.List;

@Document(collection = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    @Id
    private String id;

    private List<OrderProduct> productDetails;

    private String email;

    @Field(name = "userId", targetType = FieldType.STRING)
    private String userId;

    private PaymentDetails paymentDetails;

    @Builder.Default
    private String status = "pending";

    @JsonProperty("shipping_options")
    private List<String> shippingOptions;

    @Builder.Default
    private Double totalAmount = 0.0;

    @JsonProperty("receipt_url")
    private String receiptUrl;

    @Indexed(unique = true)
    private String sessionId;

    @JsonProperty("billing_details")
    private BillingDetails billingDetails;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
