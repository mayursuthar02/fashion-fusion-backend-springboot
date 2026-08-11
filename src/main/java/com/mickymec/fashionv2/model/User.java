package com.mickymec.fashionv2.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    private String id;

    private String fullName;

    @Builder.Default
    private String businessName = "";

    @Builder.Default
    private String brandName = "";

    @Indexed(unique = true)
    private String email;

    @JsonIgnore
    private String password;

    @Builder.Default
    private boolean isBusinessAccount = false;

    @Builder.Default
    private String profilePic = "";

    @Builder.Default
    private String address = "";

    @Builder.Default
    private String phone = "";

    @Builder.Default
    private List<String> wishlist = new ArrayList<>(); //Ref Pending

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
