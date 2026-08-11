package com.mickymec.fashionv2.service;

import com.mickymec.fashionv2.dto.UpdateProfileRequest;
import com.mickymec.fashionv2.dto.WishlistRequest;
import com.mickymec.fashionv2.model.Product;
import com.mickymec.fashionv2.model.User;
import com.mickymec.fashionv2.repository.ProductRepository;
import com.mickymec.fashionv2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;
    private final ProductRepository productRepository;


    public User updateProfile(UpdateProfileRequest request, MultipartFile profilePic) {
        User currentUser = (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        User dbUser = userRepository.findById(currentUser.getId()).orElseThrow(() ->new RuntimeException("User not found"));

//        Update feilds
        if(request.getFullName() != null){
            dbUser.setFullName(request.getFullName());
        }
        if(request.getBusinessName() != null && dbUser.isBusinessAccount()){
            dbUser.setBusinessName(request.getBusinessName());
        }
        if(request.getBrandName() != null && dbUser.isBusinessAccount()){
            dbUser.setBrandName(request.getBrandName());
        }
        if(request.getEmail() != null){
            dbUser.setEmail(request.getEmail());
        }
        if(request.getAddress() != null){
            dbUser.setAddress(request.getAddress());
        }
        if(request.getPhone() != null){
            dbUser.setPhone(request.getPhone());
        }
        if(profilePic != null && !profilePic.isEmpty()) {
            try {
                String imageUrl = cloudinaryService.uploadImage(profilePic);
                dbUser.setProfilePic(imageUrl);
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload image",e);
            }
        }
        User savedUser = userRepository.save(dbUser);
        return savedUser;
    }

    public User addWishlist(WishlistRequest request) {

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        User user = userRepository.findById(currentUser.getId()).orElseThrow(() ->new RuntimeException("User not found"));

        if (!user.getWishlist().contains(request.getProductId())) {
            user.getWishlist().add(request.getProductId());
        } else {user.getWishlist().remove(request.getProductId());
        }
        return userRepository.save(user);
    }

    public List<Product> getWishlistProducts() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        User user = userRepository.findById(currentUser.getId()).orElseThrow(() ->new RuntimeException("User not found"));

        if (user.getWishlist() == null || user.getWishlist().isEmpty()) {
            return Collections.emptyList();
        }
        return productRepository.findAllById(user.getWishlist());
    }

}
