package com.mickymec.fashionv2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@EnableMongoAuditing
@SpringBootApplication
public class FashionV2Application {

    public static void main(String[] args) {
        SpringApplication.run(FashionV2Application.class, args);
    }

}
