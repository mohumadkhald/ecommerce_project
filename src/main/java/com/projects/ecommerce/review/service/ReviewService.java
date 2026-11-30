package com.projects.ecommerce.review.service;

import com.projects.ecommerce.notification.model.Notification.NotificationType;
import com.projects.ecommerce.notification.service.NotificationService;
import com.projects.ecommerce.product.domain.Product;
import com.projects.ecommerce.product.exception.wrapper.ProductNotFoundException;
import com.projects.ecommerce.product.repository.ProductRepository;
import com.projects.ecommerce.review.dto.ReviewDto;
import com.projects.ecommerce.review.dto.ReviewRequestDto;
import com.projects.ecommerce.review.model.Review;
import com.projects.ecommerce.review.repository.ReviewRepository;
import com.projects.ecommerce.user.model.User;
import com.projects.ecommerce.user.repository.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@AllArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepo userRepo;
    private final NotificationService notificationService;

    @Transactional
    public ReviewDto createReview(Integer userId, Integer productId, ReviewRequestDto requestDto) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(String.valueOf(productId)));

        // Check if user already reviewed this product
        reviewRepository.findByProductIdAndUserId(productId, userId)
                .ifPresent(existingReview -> {
                    throw new RuntimeException("You have already reviewed this product");
                });

        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(requestDto.getRating())
                .comment(requestDto.getComment())
                .build();

        review = reviewRepository.save(review);

        // Send notification to the product owner (if different from reviewer)
        String productOwnerEmail = product.getCreatedBy();
        if (productOwnerEmail != null) {
            com.projects.ecommerce.user.model.User productOwner = userRepo.findByEmail(productOwnerEmail);
            if (productOwner != null && !productOwner.getId().equals(userId)) {
                notificationService.createNotification(
                        productOwner.getId(),
                        "مراجعة جديدة على منتجك",
                        user.getFirstname() + " " + user.getLastname() + " قيّم منتجك " + product.getProductTitle() + " بتقييم " + requestDto.getRating() + " نجوم",
                        NotificationType.NEW_REVIEW
                );
            }
        }

        return mapToDto(review);
    }

    @Transactional
    public ReviewDto updateReview(Integer userId, Integer productId, Integer reviewId, ReviewRequestDto requestDto) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only edit your own review");
        }

        review.setRating(requestDto.getRating());
        review.setComment(requestDto.getComment());

        review = reviewRepository.save(review);
        return mapToDto(review);
    }

    @Transactional
    public void deleteReview(Integer userId, Integer reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only delete your own review");
        }

        reviewRepository.delete(review);
    }

    public Page<ReviewDto> getReviewsByProductId(Integer productId, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());
        return reviewRepository.findByProductId(productId, pageable).map(this::mapToDto);
    }

    public Optional<Double> getAverageRating(Integer productId) {
        return reviewRepository.findAverageRatingByProductId(productId);
    }

    public Long getReviewCount(Integer productId) {
        return reviewRepository.countByProductId(productId);
    }

    private ReviewDto mapToDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .productId(review.getProduct().getId())
                .productTitle(review.getProduct().getProductTitle())
                .userId(review.getUser().getId())
                .userFirstname(review.getUser().getFirstname())
                .userLastname(review.getUser().getLastname())
                .userImgUrl(review.getUser().getImgUrl())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
