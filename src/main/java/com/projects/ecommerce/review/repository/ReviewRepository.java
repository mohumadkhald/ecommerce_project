package com.projects.ecommerce.review.repository;

import com.projects.ecommerce.review.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Map;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {
    
    Page<Review> findByProductId(Integer productId, Pageable pageable);
    
    List<Review> findByProductId(Integer productId);
    
    Optional<Review> findByProductIdAndUserId(Integer productId, Integer userId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId")
    Optional<Double> findAverageRatingByProductId(@Param("productId") Integer productId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.product.id = :productId")
    Long countByProductId(@Param("productId") Integer productId);
    
    @Query("SELECT r.product.id AS productId, AVG(r.rating) AS avgRating, COUNT(r) AS reviewCount " +
           "FROM Review r GROUP BY r.product.id ORDER BY avgRating DESC, reviewCount DESC")
    List<Map<String, Object>> findProductsByAverageRating();
}
