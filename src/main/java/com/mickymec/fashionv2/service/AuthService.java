package com.mickymec.fashionv2.service;

import com.mickymec.fashionv2.dto.LoginRequest;
import com.mickymec.fashionv2.dto.LoginResponse;
import com.mickymec.fashionv2.dto.RegisterRequest;
import com.mickymec.fashionv2.dto.UpdateProfileRequest;
import com.mickymec.fashionv2.model.User;
import com.mickymec.fashionv2.repository.UserRepository;
import com.mickymec.fashionv2.security.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    public Map<String, String> signup(RegisterRequest request) {
        System.out.println(request.isBusinessAccount());
        // Business Validation
        if (request.isBusinessAccount()
                && (request.getBrandName() == null
                || request.getBrandName().isBlank())) {

            throw new RuntimeException(
                    "Brand name is required for business account"
            );
        }

        if (userRepository.findByEmail(request.getEmail())
                .isPresent()) {

            throw new RuntimeException("User already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .businessName(request.getBusinessName())
                .brandName(request.getBrandName())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .isBusinessAccount(
                        request.isBusinessAccount()
                )
                .build();

        userRepository.save(user);

        return Map.of("message", "User signup successfully");
    }

    public LoginResponse login(LoginRequest request, HttpServletResponse response) {
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> new RuntimeException("Invalid email or password"));

        boolean isPasswordCorrect = passwordEncoder.matches(request.getPassword(),user.getPassword());

        if (!isPasswordCorrect) { throw new RuntimeException("Invalid Email and Password"); }

        // Generate Tokens
        String accessToken = jwtService.generateAccessToken(user.getId());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        // Access Token Cookie (15 minutes)
        Cookie accessCookie = new Cookie("accessToken", accessToken);
        accessCookie.setHttpOnly(true);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(15 * 60);
        // accessCookie.setSecure(true); // Enable in production
        response.addCookie(accessCookie);

        // Refresh Token Cookie (30 days)
        Cookie refreshCookie = new Cookie("refreshToken", refreshToken);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(30 * 24 * 60 * 60);
        // refreshCookie.setSecure(true); // Enable in production
        response.addCookie(refreshCookie);

        return LoginResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .businessName(user.getBusinessName())
                .brandName(user.getBrandName())
                .email(user.getEmail())
                .isBusinessAccount(
                        user.isBusinessAccount()
                )
                .profilePic(user.getProfilePic())
                .address(user.getAddress())
                .phone(user.getPhone())
                .wishlist(user.getWishlist())
                .build();
    }

    public Map<String, String> logout(HttpServletResponse response) {

        // Delete Access Token
        Cookie accessCookie = new Cookie("accessToken", "");
        accessCookie.setHttpOnly(true);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(0);
//    accessCookie.setSecure(true); // Enable in production
        response.addCookie(accessCookie);

        // Delete Refresh Token
        Cookie refreshCookie = new Cookie("refreshToken", "");
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(0);
//    refreshCookie.setSecure(true); // Enable in production
        response.addCookie(refreshCookie);

        return Map.of(
                "message", "User logout successfully"
        );
    }

    public void refreshToken(HttpServletRequest request, HttpServletResponse response) {

        String refreshToken = null;

        // 1. Read refreshToken cookie
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }

        // Refresh token not found
        if (refreshToken == null) {
            throw new RuntimeException("Refresh token not found");
        }

        // 2. Validate refresh token
        if (!jwtService.isRefreshTokenValid(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        // 3. Extract userId
        String userId = jwtService.extractUserIdFromRefreshToken(refreshToken);

        // 4. Generate new accessToken
        String newAccessToken = jwtService.generateAccessToken(userId);

        // 5. Set new accessToken cookie
        // Create new access token cookie
        Cookie accessCookie = new Cookie("accessToken", newAccessToken);
        accessCookie.setHttpOnly(true);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(15 * 60);
//    accessCookie.setSecure(true); // Enable in production

        response.addCookie(accessCookie);
    }
}


