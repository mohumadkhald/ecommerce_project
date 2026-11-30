package com.projects.ecommerce.wishlist.service;

import com.projects.ecommerce.notification.model.Notification.NotificationType;
import com.projects.ecommerce.notification.service.NotificationService;
import com.projects.ecommerce.product.domain.Product;
import com.projects.ecommerce.product.exception.wrapper.ProductNotFoundException;
import com.projects.ecommerce.product.repository.ProductRepository;
import com.projects.ecommerce.user.service.UserService;
import com.projects.ecommerce.wishlist.dto.WishlistItemDto;
import com.projects.ecommerce.wishlist.model.WishlistItem;
import com.projects.ecommerce.wishlist.repository.WishlistRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public WishlistItemDto addToWishlist(Integer userId, Integer productId) {
        // Check if already in wishlist
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new RuntimeException("Product is already in your wishlist");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(String.valueOf(productId)));

        WishlistItem wishlistItem = WishlistItem.builder()
                .user(com.projects.ecommerce.user.model.User.builder().id(userId).build())
                .product(product)
                .build();

        wishlistItem = wishlistRepository.save(wishlistItem);

        // Send notification to user
        notificationService.createNotification(
                userId,
                "تمت الإضافة للمفضلة",
                "تمت إضافة " + product.getProductTitle() + " إلى قائمة المفضلة الخاصة بك",
                NotificationType.WISHLIST_ADDED
        );

        return mapToDto(wishlistItem);
    }

    @Transactional
    public void removeFromWishlist(Integer userId, Integer productId) {
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    public Page<WishlistItemDto> getWishlist(Integer userId, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("addedAt").descending());
        return wishlistRepository.findByUserId(userId, pageable).map(this::mapToDto);
    }

    public int getWishlistCount(Integer userId) {
        return (int) wishlistRepository.findByUserId(userId).stream().count();
    }

    public boolean isInWishlist(Integer userId, Integer productId) {
        return wishlistRepository.existsByUserIdAndProductId(userId, productId);
    }

    private WishlistItemDto mapToDto(WishlistItem item) {
        Product product = item.getProduct();
        String imageUrl = "";
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            imageUrl = product.getImages().get(0).getUrl();
        }

        return WishlistItemDto.builder()
                .id(item.getId())
                .productId(product.getId())
                .productTitle(product.getProductTitle())
                .price(product.getPrice())
                .discountedPrice(product.getDiscountedPrice())
                .imageUrl(imageUrl)
                .addedAt(item.getAddedAt())
                .build();
    }
}
