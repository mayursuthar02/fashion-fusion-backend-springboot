package com.mickymec.fashionv2.service;

import com.mickymec.fashionv2.dto.CreateReviewRequest;
import com.mickymec.fashionv2.dto.DeleteReviewRequest;
import com.mickymec.fashionv2.dto.ReviewResponse;
import com.mickymec.fashionv2.dto.VendorReviewResponse;
import com.mickymec.fashionv2.model.Product;
import com.mickymec.fashionv2.model.Review;
import com.mickymec.fashionv2.model.User;
import com.mickymec.fashionv2.repository.ProductRepository;
import com.mickymec.fashionv2.repository.ReviewRepository;
import com.mickymec.fashionv2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public Review createReview(CreateReviewRequest request) {
        User currentUser = (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new RuntimeException("Product Not Found"));

        Review review = Review.builder()
                .userId(currentUser.getId())
                .vendorId(product.getVendorId())
                .productId(product.getId())
                .rating(request.getRating())
                .text(request.getText())
                .build();

        Review savedReview = reviewRepository.save(review);

        product.getReviews().add(savedReview.getId());
        productRepository.save(product);

        return review;
    }

    public List<ReviewResponse> getProductReviews(String productId) {
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        System.out.println("Review" + reviews);
        return reviews.stream()
                .map(review -> {
                    User user = userRepository.findById(review.getUserId()).orElse(null);

                    return ReviewResponse.builder()
                            .id(review.getId())
                            .userId(review.getUserId())
                            .fullName(user != null ? user.getFullName() : null)
                            .businessName(user != null ? user.getBusinessName() : null)
                            .profilePic(user != null ? user.getProfilePic() : null)
                            .rating(review.getRating())
                            .text(review.getText())
                            .createdAt(review.getCreatedAt())
                            .build();
                })
                .toList();
    }

    public List<VendorReviewResponse> getVendorProductReviews() {
        User currentUser = (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        List<Review> reviews = reviewRepository.findByVendorIdOrderByCreatedAtDesc(currentUser.getId());

        return reviews.stream()
                .map(review -> {

                    User reviewUser = userRepository.findById(review.getUserId()).orElse(null);

                    Product product = productRepository.findById(review.getProductId()).orElse(null);

                    return VendorReviewResponse.builder()
                            .reviewId(review.getId())

                            .userId(review.getUserId())
                            .fullName(reviewUser != null ? reviewUser.getFullName() : null)
                            .businessName(reviewUser != null ? reviewUser.getBusinessName() : null)
                            .profilePic(reviewUser != null ? reviewUser.getProfilePic() : null)

                            .productId(review.getProductId())
                            .productName(product != null ? product.getName() : null)
                            .category(product != null ? product.getCategory() : null)
                            .subCategory(product != null ? product.getSubCategory() : null)
                            .images(product != null ? product.getImages() : null)

                            .rating(review.getRating())
                            .text(review.getText())
                            .createdAt(review.getCreatedAt())
                            .build();
                })
                .toList();
    }

    public Map<String, String> deleteReview(DeleteReviewRequest request) {
        Review review = reviewRepository.findById(request.getReviewId()).orElseThrow(() -> new RuntimeException("Review not found"));
        reviewRepository.delete(review);

        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new RuntimeException("Product not found"));
        if (product.getReviews().contains(request.getReviewId())) {
            product.setReviews(
                    product.getReviews().stream().filter(id -> !id.equals(request.getReviewId())).toList()
            );
            productRepository.save(product);
        }
        return Map.of("message", "Review deleted successfully");
    }
}
