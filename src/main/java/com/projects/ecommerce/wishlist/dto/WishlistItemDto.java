package com.projects.ecommerce.wishlist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItemDto {
    private Integer id;
    private Integer productId;
    private String productTitle;
    private Double price;
    private Double discountedPrice;
    private String imageUrl;
    private LocalDateTime addedAt;
}
