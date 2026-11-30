package com.projects.ecommerce.wishlist.repository;

import com.projects.ecommerce.wishlist.model.WishlistItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<WishlistItem, Integer> {
    
    List<WishlistItem> findByUserId(Integer userId);
    
    Page<WishlistItem> findByUserId(Integer userId, Pageable pageable);
    
    Optional<WishlistItem> findByUserIdAndProductId(Integer userId, Integer productId);
    
    boolean existsByUserIdAndProductId(Integer userId, Integer productId);
    
    void deleteByUserIdAndProductId(Integer userId, Integer productId);
}
