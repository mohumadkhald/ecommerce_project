package com.projects.ecommerce.review.controller;

import com.projects.ecommerce.review.dto.ReviewDto;
import com.projects.ecommerce.review.dto.ReviewRequestDto;
import com.projects.ecommerce.review.service.ReviewService;
import com.projects.ecommerce.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/reviews")
@AllArgsConstructor
@Tag(name = "Reviews", description = "Product reviews and ratings APIs")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    @PostMapping("/products/{productId}")
    @Operation(summary = "Create a review", description = "Creates a new review for a product")
    public ResponseEntity<ReviewDto> createReview(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer productId,
            @Valid @RequestBody ReviewRequestDto requestDto) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        ReviewDto review = reviewService.createReview(userId, productId, requestDto);
        return ResponseEntity.ok(review);
    }

    @PutMapping("/{reviewId}/products/{productId}")
    @Operation(summary = "Update a review", description = "Updates an existing review")
    public ResponseEntity<ReviewDto> updateReview(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer productId,
            @PathVariable Integer reviewId,
            @Valid @RequestBody ReviewRequestDto requestDto) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        ReviewDto review = reviewService.updateReview(userId, productId, reviewId, requestDto);
        return ResponseEntity.ok(review);
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete a review", description = "Deletes a review")
    public ResponseEntity<Void> deleteReview(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer reviewId) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        reviewService.deleteReview(userId, reviewId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/products/{productId}")
    @Operation(summary = "Get product reviews", description = "Retrieves all reviews for a product with pagination")
    public ResponseEntity<Page<ReviewDto>> getReviewsByProductId(
            @PathVariable Integer productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<ReviewDto> reviews = reviewService.getReviewsByProductId(productId, page, pageSize);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/products/{productId}/average")
    @Operation(summary = "Get average rating", description = "Retrieves the average rating for a product")
    public ResponseEntity<Optional<Double>> getAverageRating(@PathVariable Integer productId) {
        Optional<Double> averageRating = reviewService.getAverageRating(productId);
        return ResponseEntity.ok(averageRating);
    }

    @GetMapping("/products/{productId}/count")
    @Operation(summary = "Get review count", description = "Retrieves the total number of reviews for a product")
    public ResponseEntity<Long> getReviewCount(@PathVariable Integer productId) {
        Long count = reviewService.getReviewCount(productId);
        return ResponseEntity.ok(count);
    }
}
