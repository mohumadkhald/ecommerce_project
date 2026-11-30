package com.projects.ecommerce.admin;

import com.projects.ecommerce.coupon.repository.CouponRepository;
import com.projects.ecommerce.order.repostiory.OrderRepository;
import com.projects.ecommerce.product.dto.AllDetailsProductDto;
import com.projects.ecommerce.product.helper.ProductMappingHelper;
import com.projects.ecommerce.product.repository.CategoryRepository;
import com.projects.ecommerce.product.repository.ProductRepository;
import com.projects.ecommerce.product.repository.SubCategoryRepository;
import com.projects.ecommerce.product.service.ProductQueryService;
import com.projects.ecommerce.review.repository.ReviewRepository;
import com.projects.ecommerce.user.repository.UserRepo;
import com.projects.ecommerce.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
@Slf4j
public class HomeController {

    private final ProductQueryService productQueryService;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final CouponRepository couponRepository;
    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final UserRepo userRepo;
    private final WishlistRepository wishlistRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getHomePageData() {
        Map<String, Object> homeData = new HashMap<>();

        // 1. Featured products (latest 8 in-stock products)
        Pageable featuredPageable = PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "createdAt"));
        var featuredPage = productQueryService.findAll(featuredPageable, null, null, null, null, true, null, null, null);
        homeData.put("featuredProducts", featuredPage.getContent());

        // 2. Best deals (products with highest discount, 8 items)
        Pageable dealsPageable = PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "discountPercent"));
        var dealsPage = productQueryService.findAll(dealsPageable, null, null, null, null, true, null, null, null);
        homeData.put("bestDeals", dealsPage.getContent().stream()
                .filter(p -> p.getDiscountPercent() != null && p.getDiscountPercent() > 0)
                .limit(8)
                .collect(Collectors.toList()));

        // 3. Trending products (random 8 in-stock)
        List<AllDetailsProductDto> allProducts = new ArrayList<>(productQueryService.findAll(
                PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "createdAt")),
                null, null, null, null, true, null, null, null
        ).getContent());
        Collections.shuffle(allProducts, new Random(System.nanoTime()));
        homeData.put("trendingProducts", allProducts.stream().limit(8).collect(Collectors.toList()));

        // 4. Top categories (all categories with their subcategories)
        var categories = categoryRepository.findAll();
        List<Map<String, Object>> categoryData = new ArrayList<>();
        for (var cat : categories) {
            Map<String, Object> catMap = new HashMap<>();
            catMap.put("id", cat.getCategoryId());
            catMap.put("name", cat.getCategoryTitle());
            catMap.put("imageUrl", cat.getImg());
            // Get subcategories for this category
            var subCats = subCategoryRepository.findByCategoryId(cat.getCategoryId());
            catMap.put("subCategories", subCats.stream().limit(4).map(sc -> {
                Map<String, Object> scMap = new HashMap<>();
                scMap.put("id", sc.getSubId());
                scMap.put("name", sc.getName());
                scMap.put("imageUrl", sc.getImg());
                return scMap;
            }).collect(Collectors.toList()));
            categoryData.add(catMap);
        }
        homeData.put("categories", categoryData);

        // 5. Active coupons
        LocalDateTime now = LocalDateTime.now();
        var activeCoupons = couponRepository.findAll().stream()
                .filter(c -> c.getIsActive() &&
                        c.getStartDate() != null && !c.getStartDate().isAfter(now) &&
                        c.getEndDate() != null && !c.getEndDate().isBefore(now) &&
                        (c.getUsageLimit() == null || c.getUsedCount() < c.getUsageLimit()))
                .limit(5)
                .collect(Collectors.toList());
        homeData.put("activeCoupons", activeCoupons.stream().map(c -> {
            Map<String, Object> couponMap = new HashMap<>();
            couponMap.put("code", c.getCode());
            couponMap.put("description", c.getDescription());
            couponMap.put("discountType", c.getDiscountType().name());
            couponMap.put("discountValue", c.getDiscountValue());
            couponMap.put("minOrderAmount", c.getMinOrderAmount());
            return couponMap;
        }).collect(Collectors.toList()));

        // 6. Products by category (for category-based sections)
        Map<String, List<AllDetailsProductDto>> productsByCategory = new HashMap<>();
        for (var cat : categories) {
            var subCats = subCategoryRepository.findByCategoryId(cat.getCategoryId());
            List<AllDetailsProductDto> catProducts = new ArrayList<>();
            for (var sc : subCats) {
                var scProducts = productQueryService.findAll(
                        PageRequest.of(0, 4, Sort.by(Sort.Direction.DESC, "createdAt")),
                        null, null, null, null, true, null, sc.getName(), null
                ).getContent();
                catProducts.addAll(scProducts);
                if (catProducts.size() >= 8) break;
            }
            productsByCategory.put(cat.getCategoryTitle(), catProducts.stream().limit(8).collect(Collectors.toList()));
        }
        homeData.put("productsByCategory", productsByCategory);

        // 7. Deals by category - products with discount from each category
        Map<String, List<AllDetailsProductDto>> dealsByCategory = new HashMap<>();
        for (var cat : categories) {
            var subCats = subCategoryRepository.findByCategoryId(cat.getCategoryId());
            List<AllDetailsProductDto> dealProducts = new ArrayList<>();
            for (var sc : subCats) {
                // Fetch products with discount from this subcategory
                var scProducts = productQueryService.findAll(
                        PageRequest.of(0, 6, Sort.by(Sort.Direction.DESC, "discountPercent")),
                        null, null, null, null, true, null, sc.getName(), null
                ).getContent();
                // Filter only products with active discount
                List<AllDetailsProductDto> discounted = scProducts.stream()
                        .filter(p -> p.getDiscountPercent() != null && p.getDiscountPercent() > 0)
                        .collect(Collectors.toList());
                dealProducts.addAll(discounted);
                if (dealProducts.size() >= 8) break;
            }
            dealsByCategory.put(cat.getCategoryTitle(), dealProducts.stream().limit(8).collect(Collectors.toList()));
        }
        homeData.put("dealsByCategory", dealsByCategory);

        // 8. Recently added products (latest 12)
        Pageable recentPageable = PageRequest.of(0, 12, Sort.by(Sort.Direction.DESC, "createdAt"));
        var recentPage = productQueryService.findAll(recentPageable, null, null, null, null, true, null, null, null);
        homeData.put("recentlyAdded", recentPage.getContent());

        // 9. Low price products (cheapest 8)
        Pageable lowPricePageable = PageRequest.of(0, 8, Sort.by(Sort.Direction.ASC, "price"));
        var lowPricePage = productQueryService.findAll(lowPricePageable, null, null, null, null, true, null, null, null);
        homeData.put("lowPriceProducts", lowPricePage.getContent());

        // 10. Highest rated products (by average review rating, 8 items)
        List<Map<String, Object>> ratedProducts = reviewRepository.findProductsByAverageRating();
        List<Integer> ratedProductIds = ratedProducts.stream()
                .map(m -> ((Number) m.get("productId")).intValue())
                .limit(8)
                .collect(Collectors.toList());
        List<AllDetailsProductDto> highestRated = new ArrayList<>();
        for (Integer pid : ratedProductIds) {
            productRepository.findById(pid).ifPresent(p -> highestRated.add(ProductMappingHelper.map2(p)));
        }
        homeData.put("highestRated", highestRated);

        // 11. Best sellers (by total quantity sold, 8 items)
        List<Map<String, Object>> soldProducts = orderRepository.findProductsByTotalSold();
        List<Integer> soldProductIds = soldProducts.stream()
                .map(m -> ((Number) m.get("productId")).intValue())
                .limit(8)
                .collect(Collectors.toList());
        List<AllDetailsProductDto> bestSellers = new ArrayList<>();
        for (Integer pid : soldProductIds) {
            productRepository.findById(pid).ifPresent(p -> bestSellers.add(ProductMappingHelper.map2(p)));
        }
        homeData.put("bestSellers", bestSellers);

        // 12. Store statistics
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalProducts", productRepository.count());
        statistics.put("totalCategories", categoryRepository.count());
        statistics.put("totalUsers", userRepo.count());
        statistics.put("totalOrders", orderRepository.count());
        statistics.put("totalReviews", reviewRepository.count());
        statistics.put("totalCoupons", couponRepository.count());
        homeData.put("statistics", statistics);

        // 13. Latest reviews (last 5 reviews with user and product info)
        var latestReviewsPage = reviewRepository.findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")));
        homeData.put("latestReviews", latestReviewsPage.getContent().stream().map(r -> {
            Map<String, Object> reviewMap = new HashMap<>();
            reviewMap.put("id", r.getId());
            reviewMap.put("rating", r.getRating());
            reviewMap.put("comment", r.getComment());
            reviewMap.put("createdAt", r.getCreatedAt());
            if (r.getUser() != null) {
                reviewMap.put("userName", r.getUser().getFirstname() + " " + r.getUser().getLastname());
            }
            if (r.getProduct() != null) {
                reviewMap.put("productTitle", r.getProduct().getProductTitle());
                reviewMap.put("productId", r.getProduct().getId());
            }
            return reviewMap;
        }).collect(Collectors.toList()));

        // 14. Most wishlisted products (top 8 products added to wishlists)
        var allWishlistItems = wishlistRepository.findAll();
        Map<Integer, Long> wishlistCount = allWishlistItems.stream()
                .collect(Collectors.groupingBy(w -> w.getProduct().getId(), Collectors.counting()));
        List<Integer> wishlistedProductIds = wishlistCount.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(8)
                .collect(Collectors.toList());
        List<AllDetailsProductDto> mostWishlisted = new ArrayList<>();
        for (Integer pid : wishlistedProductIds) {
            productRepository.findById(pid).ifPresent(p -> mostWishlisted.add(ProductMappingHelper.map2(p)));
        }
        homeData.put("mostWishlisted", mostWishlisted);

        // 15. Low stock products (products with quantity <= 5, 8 items)
        Pageable lowStockPageable = PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "createdAt"));
        var allForLowStock = productQueryService.findAll(lowStockPageable, null, null, null, null, true, null, null, null);
        List<AllDetailsProductDto> lowStockProducts = allForLowStock.getContent().stream()
                .filter(p -> p.getProductVariations() != null &&
                        p.getProductVariations().stream().mapToLong(v -> v.getQuantity()).sum() <= 5)
                .limit(8)
                .collect(Collectors.toList());
        homeData.put("lowStockProducts", lowStockProducts);

        // 16. New sellers (latest 5 registered users)
        var latestUsers = userRepo.findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")));
        homeData.put("newSellers", latestUsers.getContent().stream().map(u -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", u.getId());
            userMap.put("name", u.getFirstname() + " " + u.getLastname());
            userMap.put("email", u.getEmail());
            userMap.put("joinedAt", u.getCreatedAt());
            return userMap;
        }).collect(Collectors.toList()));

        return ResponseEntity.ok(homeData);
    }
}
