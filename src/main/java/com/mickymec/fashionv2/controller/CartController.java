package com.mickymec.fashionv2.controller;

import com.mickymec.fashionv2.dto.AddToCartRequest;
import com.mickymec.fashionv2.dto.DeleteCartRequest;
import com.mickymec.fashionv2.dto.UpdateCartQuantityRequest;
import com.mickymec.fashionv2.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add-to-cart")
    public ResponseEntity<?> addToCart(@Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addToCart(request));
    }

    @GetMapping("/get-cart-items")
    public ResponseEntity<?> getCartItems() {
        return ResponseEntity.ok(cartService.getCartItems());
    }

    @PutMapping("/update-quantity")
    public ResponseEntity<?> updateQuantity(@Valid @RequestBody UpdateCartQuantityRequest request) {
        return ResponseEntity.ok(cartService.updateQuantity(request));
    }

    @DeleteMapping("/delete-cart")
    public ResponseEntity<?> deleteCart(@Valid @RequestBody DeleteCartRequest request) {
        return ResponseEntity.ok(cartService.deleteCart(request));
    }

    @DeleteMapping("/delete-user-carts")
    public ResponseEntity<?> deleteUserCarts() {
        return ResponseEntity.ok(Map.of("message",cartService.deleteUserCarts()));
    }
}
