package com.mickymec.fashionv2.controller;


import com.mickymec.fashionv2.dto.CreateReviewRequest;
import com.mickymec.fashionv2.dto.DeleteReviewRequest;
import com.mickymec.fashionv2.model.Review;
import com.mickymec.fashionv2.repository.ReviewRepository;
import com.mickymec.fashionv2.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/create")
    public ResponseEntity<Review> createReview(@Valid @RequestBody CreateReviewRequest request) {
//        System.out.println("Create Review API Called");
        Review review = reviewService.createReview(request);
        return ResponseEntity.ok(review);
    }

    @GetMapping("/by-product/{productId}")
    public ResponseEntity<?> getProductReviews(@PathVariable String productId) {
        return ResponseEntity.ok(
                reviewService.getProductReviews(productId)
        );

    }

    @GetMapping("/get-vender-product-reviews")
    public ResponseEntity<?> getVendorProductReviews() {
        return ResponseEntity.ok(reviewService.getVendorProductReviews());
    }

    @PostMapping("/delete")
    public ResponseEntity<?> deleteReview(@Valid @RequestBody DeleteReviewRequest request) {
        return ResponseEntity.ok(reviewService.deleteReview(request));
    }
}
