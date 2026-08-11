package com.mickymec.fashionv2.controller;

import com.mickymec.fashionv2.dto.UpdateProfileRequest;
import com.mickymec.fashionv2.dto.WishlistRequest;
import com.mickymec.fashionv2.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PutMapping("/update-profile")
    public ResponseEntity<?> updateProfile(@ModelAttribute UpdateProfileRequest request,@RequestParam(value = "profilePic", required = false) MultipartFile profilePic) {
        return  ResponseEntity.ok(userService.updateProfile(request,profilePic));
    }

    @PostMapping("/add-wishlist")
    public ResponseEntity<?> addWishlist(@Valid @RequestBody WishlistRequest request) {
        return ResponseEntity.ok(userService.addWishlist(request));
    }

    @GetMapping("/get-wishlist")
    public ResponseEntity<?> getWishlistProducts() {
        return ResponseEntity.ok(userService.getWishlistProducts());
    }
}
