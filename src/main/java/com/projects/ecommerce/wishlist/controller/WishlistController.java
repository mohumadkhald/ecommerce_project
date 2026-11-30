package com.projects.ecommerce.wishlist.controller;

import com.projects.ecommerce.wishlist.dto.WishlistItemDto;
import com.projects.ecommerce.wishlist.service.WishlistService;
import com.projects.ecommerce.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@AllArgsConstructor
@Tag(name = "Wishlist", description = "Wishlist management APIs")
public class WishlistController {

    private final WishlistService wishlistService;
    private final UserService userService;

    @PostMapping("/products/{productId}")
    @Operation(summary = "Add to wishlist", description = "Adds a product to the user's wishlist")
    public ResponseEntity<WishlistItemDto> addToWishlist(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer productId) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        WishlistItemDto item = wishlistService.addToWishlist(userId, productId);
        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/products/{productId}")
    @Operation(summary = "Remove from wishlist", description = "Removes a product from the user's wishlist")
    public ResponseEntity<Void> removeFromWishlist(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer productId) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        wishlistService.removeFromWishlist(userId, productId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @Operation(summary = "Get wishlist", description = "Retrieves the user's wishlist with pagination")
    public ResponseEntity<Page<WishlistItemDto>> getWishlist(
            @RequestHeader("Authorization") String jwtToken,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        Page<WishlistItemDto> wishlist = wishlistService.getWishlist(userId, page, pageSize);
        return ResponseEntity.ok(wishlist);
    }

    @GetMapping("/count")
    @Operation(summary = "Get wishlist count", description = "Retrieves the number of items in the user's wishlist")
    public ResponseEntity<Integer> getWishlistCount(
            @RequestHeader("Authorization") String jwtToken) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        int count = wishlistService.getWishlistCount(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/products/{productId}/check")
    @Operation(summary = "Check if product is in wishlist", description = "Checks if a product is in the user's wishlist")
    public ResponseEntity<Boolean> isInWishlist(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer productId) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        boolean isInWishlist = wishlistService.isInWishlist(userId, productId);
        return ResponseEntity.ok(isInWishlist);
    }
}
