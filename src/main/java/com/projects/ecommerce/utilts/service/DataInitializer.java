package com.projects.ecommerce.utilts.service;

import com.projects.ecommerce.coupon.model.Coupon;
import com.projects.ecommerce.coupon.repository.CouponRepository;
import com.projects.ecommerce.order.model.*;
import com.projects.ecommerce.order.repostiory.OrderRepository;
import com.projects.ecommerce.product.domain.*;
import com.projects.ecommerce.product.repository.CategoryRepository;
import com.projects.ecommerce.product.repository.ProductRepository;
import com.projects.ecommerce.product.repository.SubCategoryRepository;
import com.projects.ecommerce.review.model.Review;
import com.projects.ecommerce.review.repository.ReviewRepository;
import com.projects.ecommerce.user.model.AccountStatus;
import com.projects.ecommerce.user.model.AuthProvider;
import com.projects.ecommerce.user.model.EmailVerification;
import com.projects.ecommerce.user.model.Role;
import com.projects.ecommerce.user.model.User;
import com.projects.ecommerce.user.repository.UserRepo;
import com.projects.ecommerce.wishlist.model.WishlistItem;
import com.projects.ecommerce.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final UserRepo userRepo;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final WishlistRepository wishlistRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // Delete existing data to allow re-initialization
        log.info("Clearing existing data for re-initialization...");
        wishlistRepository.deleteAll();
        reviewRepository.deleteAll();
        orderRepository.deleteAll();
        couponRepository.deleteAll();
        productRepository.deleteAll();
        subCategoryRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepo.deleteAll();
        log.info("All data cleared.");

        log.info("Starting data initialization...");
        initializeCategories();
        initializeSubCategories();
        initializeProducts();
        initializeCoupons();
        initializeUsers();
        initializeOrders();
        initializeReviews();
        initializeWishlist();
        log.info("Data initialization completed successfully!");
    }

    private void initializeCategories() {
        List<Category> categories = List.of(
            Category.builder().categoryTitle("Electronics").description("Electronic devices and accessories").img("https://images.unsplash.com/photo-1498049794561-7780e7231661?w=400").build(),
            Category.builder().categoryTitle("Clothing").description("Men and women clothing").img("https://images.unsplash.com/photo-1445205170230-053b83016050?w=400").build(),
            Category.builder().categoryTitle("Home & Kitchen").description("Home appliances and kitchen items").img("https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400").build(),
            Category.builder().categoryTitle("Books").description("Books in various genres").img("https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400").build(),
            Category.builder().categoryTitle("Sports").description("Sports equipment and accessories").img("https://images.unsplash.com/photo-1461896836934-ffe607ba8211?w=400").build(),
            Category.builder().categoryTitle("Beauty").description("Beauty and personal care products").img("https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400").build(),
            Category.builder().categoryTitle("Toys").description("Toys and games for kids").img("https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=400").build(),
            Category.builder().categoryTitle("Grocery").description("Food and grocery items").img("https://images.unsplash.com/photo-1542838132-92c53300491e?w=400").build()
        );
        categoryRepository.saveAll(categories);
        log.info("Initialized {} categories", categories.size());
    }

    private void initializeSubCategories() {
        List<Category> categories = categoryRepository.findAll();
        Map<String, Category> categoryMap = new HashMap<>();
        for (Category c : categories) {
            categoryMap.put(c.getCategoryTitle(), c);
        }

        List<SubCategory> subCategories = new ArrayList<>();

        // Electronics subcategories
        Category electronics = categoryMap.get("Electronics");
        subCategories.addAll(List.of(
            SubCategory.builder().name("Smartphones").img("https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400").description("Mobile phones and accessories").category(electronics).build(),
            SubCategory.builder().name("Laptops").img("https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400").description("Laptops and notebooks").category(electronics).build(),
            SubCategory.builder().name("Headphones").img("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400").description("Headphones and earbuds").category(electronics).build(),
            SubCategory.builder().name("Smart Watches").img("https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400").description("Smart watches and fitness trackers").category(electronics).build(),
            SubCategory.builder().name("Cameras").img("https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400").description("Digital cameras and accessories").category(electronics).build(),
            SubCategory.builder().name("Tablets").img("https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400").description("Tablets and e-readers").category(electronics).build()
        ));

        // Clothing subcategories
        Category clothing = categoryMap.get("Clothing");
        subCategories.addAll(List.of(
            SubCategory.builder().name("Men T-Shirts").img("https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400").description("Men casual and formal t-shirts").category(clothing).build(),
            SubCategory.builder().name("Women Dresses").img("https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400").description("Women dresses and gowns").category(clothing).build(),
            SubCategory.builder().name("Shoes").img("https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400").description("Shoes for men and women").category(clothing).build(),
            SubCategory.builder().name("Jackets").img("https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400").description("Jackets and coats").category(clothing).build(),
            SubCategory.builder().name("Accessories").img("https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400").description("Fashion accessories").category(clothing).build()
        ));

        // Home & Kitchen subcategories
        Category homeKitchen = categoryMap.get("Home & Kitchen");
        subCategories.addAll(List.of(
            SubCategory.builder().name("Cookware").img("https://images.unsplash.com/photo-1556909114-44e3e70034e2?w=400").description("Pots, pans and cooking utensils").category(homeKitchen).build(),
            SubCategory.builder().name("Kitchen Appliances").img("https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400").description("Blenders, toasters and more").category(homeKitchen).build(),
            SubCategory.builder().name("Furniture").img("https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400").description("Home furniture and decor").category(homeKitchen).build(),
            SubCategory.builder().name("Bedding").img("https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400").description("Bed sheets, pillows and blankets").category(homeKitchen).build()
        ));

        // Books subcategories
        Category books = categoryMap.get("Books");
        subCategories.addAll(List.of(
            SubCategory.builder().name("Fiction").img("https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400").description("Fiction books and novels").category(books).build(),
            SubCategory.builder().name("Non-Fiction").img("https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400").description("Non-fiction and educational books").category(books).build(),
            SubCategory.builder().name("Children Books").img("https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=400").description("Books for children").category(books).build()
        ));

        // Sports subcategories
        Category sports = categoryMap.get("Sports");
        subCategories.addAll(List.of(
            SubCategory.builder().name("Fitness Equipment").img("https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=400").description("Gym and fitness equipment").category(sports).build(),
            SubCategory.builder().name("Outdoor Sports").img("https://images.unsplash.com/photo-1551698618-1dfe5d97d256?w=400").description("Outdoor sports gear").category(sports).build(),
            SubCategory.builder().name("Sports Apparel").img("https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400").description("Sports clothing and shoes").category(sports).build()
        ));

        // Beauty subcategories
        Category beauty = categoryMap.get("Beauty");
        subCategories.addAll(List.of(
            SubCategory.builder().name("Skincare").img("https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400").description("Skincare products").category(beauty).build(),
            SubCategory.builder().name("Makeup").img("https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400").description("Makeup and cosmetics").category(beauty).build(),
            SubCategory.builder().name("Hair Care").img("https://images.unsplash.com/photo-1522338242992-e1a54571a9f7?w=400").description("Hair care products").category(beauty).build()
        ));

        // Toys subcategories
        Category toys = categoryMap.get("Toys");
        subCategories.addAll(List.of(
            SubCategory.builder().name("Action Figures").img("https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=400").description("Action figures and collectibles").category(toys).build(),
            SubCategory.builder().name("Board Games").img("https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400").description("Board games and puzzles").category(toys).build(),
            SubCategory.builder().name("Educational Toys").img("https://images.unsplash.com/photo-1596461404969-9ae70f2830c1?w=400").description("Educational and learning toys").category(toys).build()
        ));

        // Grocery subcategories
        Category grocery = categoryMap.get("Grocery");
        subCategories.addAll(List.of(
            SubCategory.builder().name("Snacks").img("https://images.unsplash.com/photo-1599490659213-e2b9527bd087?w=400").description("Snacks and chips").category(grocery).build(),
            SubCategory.builder().name("Beverages").img("https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400").description("Drinks and beverages").category(grocery).build(),
            SubCategory.builder().name("Organic Food").img("https://images.unsplash.com/photo-1542838132-92c53300491e?w=400").description("Organic and healthy food").category(grocery).build()
        ));

        subCategoryRepository.saveAll(subCategories);
        log.info("Initialized {} sub-categories", subCategories.size());
    }

    private void initializeProducts() {
        List<Category> categories = categoryRepository.findAll();
        Map<String, Category> categoryMap = new HashMap<>();
        for (Category c : categories) {
            categoryMap.put(c.getCategoryTitle(), c);
        }
        List<SubCategory> allSubCategories = subCategoryRepository.findAll();
        Map<String, SubCategory> subCategoryMap = new HashMap<>();
        for (SubCategory sc : allSubCategories) {
            subCategoryMap.put(sc.getName(), sc);
        }

        List<Product> products = new ArrayList<>();

        // Smartphones
        products.addAll(createProductBatch("iPhone 15 Pro", 999.99, 10, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 5),
            createVariation(Color.white, Size.NO_SIZE, 3),
            createVariation(Color.blue, Size.NO_SIZE, 2)
        ), "https://images.unsplash.com/photo-1592286927505-b1e5d1dd3d2e?w=400"));

        products.addAll(createProductBatch("Samsung Galaxy S24", 849.99, 15, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 8),
            createVariation(Color.green, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=400"));

        products.addAll(createProductBatch("Google Pixel 8", 699.99, 8, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 4),
            createVariation(Color.white, Size.NO_SIZE, 4)
        ), "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=400"));

        products.addAll(createProductBatch("OnePlus 12", 799.99, 12, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 6),
            createVariation(Color.black, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400"));

        // Laptops
        products.addAll(createProductBatch("MacBook Pro 14 inch", 1999.99, 5, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 3),
            createVariation(Color.white, Size.NO_SIZE, 2)
        ), "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400"));

        products.addAll(createProductBatch("Dell XPS 15", 1299.99, 10, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 5),
            createVariation(Color.white, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=400"));

        products.addAll(createProductBatch("HP Spectre x360", 1149.99, 7, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 4),
            createVariation(Color.blue, Size.NO_SIZE, 3)
        ), "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400"));

        products.addAll(createProductBatch("Lenovo ThinkPad X1", 1399.99, 6, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1544731612-de7f96afe05f?w=400"));

        // Headphones
        products.addAll(createProductBatch("Sony WH-1000XM5", 349.99, 20, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10),
            createVariation(Color.white, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400"));

        products.addAll(createProductBatch("AirPods Pro 2", 249.99, 25, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400"));

        products.addAll(createProductBatch("Bose QuietComfort Ultra", 329.99, 15, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 8),
            createVariation(Color.white, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400"));

        // Smart Watches
        products.addAll(createProductBatch("Apple Watch Series 9", 399.99, 12, subCategoryMap.get("Smart Watches"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 6),
            createVariation(Color.white, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1546868871-af0de0ae72be?w=400"));

        products.addAll(createProductBatch("Samsung Galaxy Watch 6", 299.99, 10, subCategoryMap.get("Smart Watches"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 5),
            createVariation(Color.white, Size.MEDIUM, 5)
        ), "https://images.unsplash.com/photo-1579586337278-3befd40cc1c7?w=400"));

        // Men T-Shirts
        products.addAll(createProductBatch("Classic Cotton T-Shirt", 29.99, 50, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.red, Size.SMALL, 10),
            createVariation(Color.red, Size.MEDIUM, 10),
            createVariation(Color.blue, Size.LARGE, 10),
            createVariation(Color.black, Size.EXTRA_LARGE, 10),
            createVariation(Color.white, Size.MEDIUM, 10)
        ), "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400"));

        products.addAll(createProductBatch("Premium Polo Shirt", 49.99, 30, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.green, Size.MEDIUM, 10),
            createVariation(Color.blue, Size.LARGE, 10),
            createVariation(Color.black, Size.SMALL, 10)
        ), "https://images.unsplash.com/photo-1586790170083-2f9ceadc732d?w=400"));

        products.addAll(createProductBatch("Graphic Print Tee", 24.99, 40, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 15),
            createVariation(Color.white, Size.LARGE, 15),
            createVariation(Color.red, Size.SMALL, 10)
        ), "https://images.unsplash.com/photo-1503341504253-dff4835c56b7?w=400"));

        // Women Dresses
        products.addAll(createProductBatch("Summer Floral Dress", 59.99, 25, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.yellow, Size.SMALL, 8),
            createVariation(Color.green, Size.MEDIUM, 8),
            createVariation(Color.red, Size.LARGE, 9)
        ), "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400"));

        products.addAll(createProductBatch("Elegant Evening Gown", 129.99, 15, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.black, Size.SMALL, 5),
            createVariation(Color.red, Size.MEDIUM, 5),
            createVariation(Color.blue, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1566174053879-31528523f8ae?w=400"));

        products.addAll(createProductBatch("Casual Maxi Dress", 44.99, 20, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.white, Size.MEDIUM, 10),
            createVariation(Color.blue, Size.LARGE, 10)
        ), "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=400"));

        // Shoes
        products.addAll(createProductBatch("Nike Air Max 270", 149.99, 30, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.black, Size.LARGE, 10),
            createVariation(Color.white, Size.MEDIUM, 10),
            createVariation(Color.red, Size.EXTRA_LARGE, 10)
        ), "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400"));

        products.addAll(createProductBatch("Adidas Ultraboost 22", 179.99, 20, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 7),
            createVariation(Color.blue, Size.LARGE, 7),
            createVariation(Color.white, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=400"));

        products.addAll(createProductBatch("Puma RS-X", 119.99, 15, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.white, Size.MEDIUM, 8),
            createVariation(Color.red, Size.LARGE, 7)
        ), "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=400"));

        // Jackets
        products.addAll(createProductBatch("Leather Biker Jacket", 199.99, 10, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 5),
            createVariation(Color.black, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400"));

        products.addAll(createProductBatch("Denim Jacket", 89.99, 20, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.blue, Size.MEDIUM, 7),
            createVariation(Color.blue, Size.LARGE, 7),
            createVariation(Color.black, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1576995853123-5a10305d93c0?w=400"));

        // Cookware
        products.addAll(createProductBatch("Stainless Steel Cookware Set", 149.99, 15, subCategoryMap.get("Cookware"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1556909114-44e3e70034e2?w=400"));

        products.addAll(createProductBatch("Non-Stick Frying Pan", 39.99, 30, subCategoryMap.get("Cookware"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 15),
            createVariation(Color.black, Size.LARGE, 15)
        ), "https://images.unsplash.com/photo-1585515320310-259814833e62?w=400"));

        // Kitchen Appliances
        products.addAll(createProductBatch("KitchenAid Blender", 249.99, 10, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 5),
            createVariation(Color.white, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400"));

        products.addAll(createProductBatch("Cuisinart Toaster", 79.99, 20, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10),
            createVariation(Color.white, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1585515320310-259814833e62?w=400"));

        // Furniture
        products.addAll(createProductBatch("Modern Sofa Set", 899.99, 5, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.black, Size.LARGE, 3),
            createVariation(Color.white, Size.EXTRA_LARGE, 2)
        ), "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400"));

        products.addAll(createProductBatch("Wooden Dining Table", 449.99, 8, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.brown, Size.LARGE, 4),
            createVariation(Color.brown, Size.EXTRA_LARGE, 4)
        ), "https://images.unsplash.com/photo-1617806118233-18e1de247200?w=400"));

        // Bedding
        products.addAll(createProductBatch("Egyptian Cotton Sheet Set", 79.99, 25, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.white, Size.MEDIUM, 10),
            createVariation(Color.white, Size.LARGE, 15)
        ), "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400"));

        // Fiction Books
        products.addAll(createProductBatch("The Great Gatsby", 14.99, 50, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 50)
        ), "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400"));

        products.addAll(createProductBatch("To Kill a Mockingbird", 12.99, 40, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400"));

        products.addAll(createProductBatch("1984 by George Orwell", 11.99, 35, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1541963463532-d68292c34b19?w=400"));

        // Fitness Equipment
        products.addAll(createProductBatch("Yoga Mat Premium", 39.99, 30, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.blue, Size.MEDIUM, 15),
            createVariation(Color.purple, Size.LARGE, 15)
        ), "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400"));

        products.addAll(createProductBatch("Dumbbell Set 20kg", 89.99, 15, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 15)
        ), "https://images.unsplash.com/photo-1583454110551-21f2fa2afe68?w=400"));

        // Skincare
        products.addAll(createProductBatch("Moisturizing Face Cream", 34.99, 40, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400"));

        products.addAll(createProductBatch("Vitamin C Serum", 24.99, 35, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400"));

        // Makeup
        products.addAll(createProductBatch("Lipstick Collection", 49.99, 20, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 10),
            createVariation(Color.pink, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400"));

        // Action Figures
        products.addAll(createProductBatch("Marvel Spider-Man Figure", 29.99, 25, subCategoryMap.get("Action Figures"), Set.of(
            createVariation(Color.red, Size.MEDIUM, 13),
            createVariation(Color.blue, Size.MEDIUM, 12)
        ), "https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=400"));

        // Board Games
        products.addAll(createProductBatch("Monopoly Classic", 24.99, 20, subCategoryMap.get("Board Games"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400"));

        // Snacks
        products.addAll(createProductBatch("Mixed Nuts Premium", 19.99, 50, subCategoryMap.get("Snacks"), Set.of(
            createVariation(Color.no_color, Size.MEDIUM, 25),
            createVariation(Color.no_color, Size.LARGE, 25)
        ), "https://images.unsplash.com/photo-1599490659213-e2b9527bd087?w=400"));

        // Beverages
        products.addAll(createProductBatch("Organic Green Tea", 9.99, 60, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 60)
        ), "https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400"));

        // Tablets
        products.addAll(createProductBatch("iPad Air", 599.99, 10, subCategoryMap.get("Tablets"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 5),
            createVariation(Color.white, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400"));

        // Cameras
        products.addAll(createProductBatch("Canon EOS R6", 2499.99, 5, subCategoryMap.get("Cameras"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400"));


        // Fitness Equipment
        products.addAll(createProductBatch("Yoga Mat Premium", 29.99, 40, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 20),
            createVariation(Color.purple, Size.NO_SIZE, 10),
            createVariation(Color.blue, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400"));

        products.addAll(createProductBatch("Adjustable Dumbbells 25kg", 79.99, 15, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?w=400"));

        products.addAll(createProductBatch("Resistance Bands Set", 19.99, 50, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 20),
            createVariation(Color.blue, Size.NO_SIZE, 15),
            createVariation(Color.green, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1598289431512-b97b0917affc?w=400"));

        products.addAll(createProductBatch("Pull Up Bar Doorway", 34.99, 25, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1598971639058-fab3c3109a00?w=400"));

        // Outdoor Sports
        products.addAll(createProductBatch("Camping Tent 4 Person", 149.99, 10, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.green, Size.LARGE, 5),
            createVariation(Color.blue, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=400"));

        products.addAll(createProductBatch("Hiking Backpack 50L", 69.99, 20, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.black, Size.LARGE, 10),
            createVariation(Color.blue, Size.LARGE, 10)
        ), "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400"));

        products.addAll(createProductBatch("Mountain Bike 26 inch", 299.99, 8, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.red, Size.LARGE, 4),
            createVariation(Color.black, Size.LARGE, 4)
        ), "https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?w=400"));

        products.addAll(createProductBatch("Fishing Rod Combo", 49.99, 30, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 15),
            createVariation(Color.black, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=400"));

        // Sports Apparel
        products.addAll(createProductBatch("Running Shoes Pro", 119.99, 25, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.black, Size.SMALL, 5),
            createVariation(Color.black, Size.MEDIUM, 5),
            createVariation(Color.blue, Size.LARGE, 5),
            createVariation(Color.red, Size.MEDIUM, 5),
            createVariation(Color.white, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400"));

        products.addAll(createProductBatch("Sports Jersey", 39.99, 40, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.red, Size.SMALL, 8),
            createVariation(Color.red, Size.MEDIUM, 8),
            createVariation(Color.blue, Size.LARGE, 8),
            createVariation(Color.white, Size.MEDIUM, 8),
            createVariation(Color.black, Size.LARGE, 8)
        ), "https://images.unsplash.com/photo-1560762484-515a5695e669?w=400"));

        products.addAll(createProductBatch("Compression Leggings", 34.99, 35, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.black, Size.SMALL, 10),
            createVariation(Color.black, Size.MEDIUM, 10),
            createVariation(Color.purple, Size.LARGE, 15)
        ), "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?w=400"));

        // Skincare
        products.addAll(createProductBatch("Moisturizing Face Cream", 34.99, 30, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400"));

        products.addAll(createProductBatch("Sunscreen SPF 50", 19.99, 45, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 45)
        ), "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400"));

        products.addAll(createProductBatch("Face Mask Set 10pcs", 14.99, 60, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.pink, Size.NO_SIZE, 30),
            createVariation(Color.white, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1596755389378-c31d21fd1273?w=400"));

        // Makeup
        products.addAll(createProductBatch("Eyeshadow Palette 18 Colors", 29.99, 25, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.pink, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400"));

        products.addAll(createProductBatch("Foundation Brush Set", 15.99, 40, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400"));

        products.addAll(createProductBatch("Mascara Waterproof", 12.99, 50, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 50)
        ), "https://images.unsplash.com/photo-1631214524020-7e18db9a8cf9?w=400"));

        // Hair Care
        products.addAll(createProductBatch("Hair Dryer Professional", 59.99, 15, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 8),
            createVariation(Color.pink, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1522338242992-e1a54571a9f7?w=400"));

        products.addAll(createProductBatch("Shampoo Organic 500ml", 16.99, 40, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 20),
            createVariation(Color.purple, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1585232350437-e0f4810244cb?w=400"));

        products.addAll(createProductBatch("Hair Straightener Ceramic", 44.99, 20, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10),
            createVariation(Color.pink, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1560859657-c4659e782488?w=400"));

        // Educational Toys
        products.addAll(createProductBatch("LEGO City Set 500pcs", 49.99, 15, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1596461404969-9ae70f2830c1?w=400"));

        products.addAll(createProductBatch("Science Experiment Kit", 34.99, 20, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1530099486328-e021101a494a?w=400"));

        products.addAll(createProductBatch("Wooden Puzzle 1000pcs", 19.99, 30, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1606503153255-59d8b8b82176?w=400"));

        // Snacks
        products.addAll(createProductBatch("Dark Chocolate Bar 100g", 4.99, 80, subCategoryMap.get("Snacks"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 80)
        ), "https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400"));

        products.addAll(createProductBatch("Popcorn Variety Pack", 12.99, 40, subCategoryMap.get("Snacks"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1560518883-ce4907543506?w=400"));

        // Beverages
        products.addAll(createProductBatch("Cold Brew Coffee 1L", 8.99, 50, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 50)
        ), "https://images.unsplash.com/photo-1495474472283-4d777fe9246d?w=400"));

        products.addAll(createProductBatch("Fresh Orange Juice 1L", 5.99, 35, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?w=400"));

        // Organic Food
        products.addAll(createProductBatch("Organic Honey 500g", 14.99, 25, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=400"));

        products.addAll(createProductBatch("Quinoa Grain 1kg", 11.99, 30, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400"));

        products.addAll(createProductBatch("Almond Butter 400g", 9.99, 20, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=400"));

        // More Electronics - Headphones
        products.addAll(createProductBatch("Wireless Earbuds Pro", 79.99, 30, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15),
            createVariation(Color.white, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1590658268037-6bf12f032f55?w=400"));

        products.addAll(createProductBatch("Noise Cancelling Headphones", 199.99, 12, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 6),
            createVariation(Color.silver, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400"));

        // More Electronics - Smart Watches
        products.addAll(createProductBatch("Smart Watch Series 9", 399.99, 10, subCategoryMap.get("Smart Watches"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 5),
            createVariation(Color.silver, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1546868871-af0de0ae72be?w=400"));

        products.addAll(createProductBatch("Fitness Tracker Band", 49.99, 25, subCategoryMap.get("Smart Watches"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15),
            createVariation(Color.purple, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=400"));

        // More Clothing - Men T-Shirts
        products.addAll(createProductBatch("Cotton Polo Shirt", 29.99, 35, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.blue, Size.SMALL, 7),
            createVariation(Color.blue, Size.MEDIUM, 7),
            createVariation(Color.white, Size.LARGE, 7),
            createVariation(Color.black, Size.MEDIUM, 7),
            createVariation(Color.red, Size.LARGE, 7)
        ), "https://images.unsplash.com/photo-1586790170083-2f9ceadc732b?w=400"));

        products.addAll(createProductBatch("Graphic Print T-Shirt", 19.99, 40, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.black, Size.SMALL, 8),
            createVariation(Color.white, Size.MEDIUM, 8),
            createVariation(Color.blue, Size.LARGE, 8),
            createVariation(Color.red, Size.MEDIUM, 8),
            createVariation(Color.green, Size.LARGE, 8)
        ), "https://images.unsplash.com/photo-1503341504253-dff4f37c0773?w=400"));

        // More Clothing - Women Dresses
        products.addAll(createProductBatch("Summer Floral Dress", 49.99, 20, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.pink, Size.SMALL, 5),
            createVariation(Color.pink, Size.MEDIUM, 5),
            createVariation(Color.blue, Size.LARGE, 5),
            createVariation(Color.green, Size.MEDIUM, 5)
        ), "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400"));

        products.addAll(createProductBatch("Evening Cocktail Dress", 89.99, 15, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.black, Size.SMALL, 5),
            createVariation(Color.red, Size.MEDIUM, 5),
            createVariation(Color.purple, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1566174053879-315184598f78?w=400"));

        // More Clothing - Shoes
        products.addAll(createProductBatch("Leather Sneakers", 69.99, 20, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.white, Size.SMALL, 5),
            createVariation(Color.white, Size.MEDIUM, 5),
            createVariation(Color.black, Size.LARGE, 5),
            createVariation(Color.black, Size.MEDIUM, 5)
        ), "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?w=400"));

        products.addAll(createProductBatch("Casual Loafers", 54.99, 18, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.brown, Size.MEDIUM, 6),
            createVariation(Color.brown, Size.LARGE, 6),
            createVariation(Color.black, Size.MEDIUM, 6)
        ), "https://images.unsplash.com/photo-1533867617858-e7b97e060509?w=400"));

        // More Home & Kitchen - Bedding
        products.addAll(createProductBatch("Cotton Bed Sheet Set", 39.99, 25, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.white, Size.LARGE, 10),
            createVariation(Color.blue, Size.MEDIUM, 10),
            createVariation(Color.pink, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400"));

        products.addAll(createProductBatch("Memory Foam Pillow", 29.99, 30, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?w=400"));

        // More Books - Fiction
        products.addAll(createProductBatch("Mystery Novel Bestseller", 14.99, 40, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400"));

        products.addAll(createProductBatch("Romance Book Collection", 24.99, 20, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.pink, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400"));

        // More Books - Non-Fiction
        products.addAll(createProductBatch("Self Help Bestseller", 16.99, 30, subCategoryMap.get("Non-Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1589829085413-56de8ae18c73?w=400"));

        products.addAll(createProductBatch("Cooking Recipes Book", 22.99, 25, subCategoryMap.get("Non-Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1556909114-44e3e70034e2?w=400"));

        // More Books - Children
        products.addAll(createProductBatch("Kids Picture Book Set", 19.99, 35, subCategoryMap.get("Children Books"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=400"));

        // More Toys - Action Figures
        products.addAll(createProductBatch("Batman Action Figure", 24.99, 20, subCategoryMap.get("Action Figures"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1604654893657-dbb34484aa57?w=400"));

        products.addAll(createProductBatch("Naruto Figure Set", 34.99, 15, subCategoryMap.get("Action Figures"), Set.of(
            createVariation(Color.orange, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1587654780291-39c9404d7dd0?w=400"));

        // === Additional products to reach 300+ distributed across all subcategories ===

        // More Smartphones
        products.addAll(createProductBatch("Xiaomi 14 Pro", 649.99, 18, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 9), createVariation(Color.blue, Size.NO_SIZE, 9)
        ), "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=400"));
        products.addAll(createProductBatch("Motorola Edge 40", 549.99, 14, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 7), createVariation(Color.black, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=400"));
        products.addAll(createProductBatch("Sony Xperia 1 V", 899.99, 8, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 4), createVariation(Color.white, Size.NO_SIZE, 4)
        ), "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400"));
        products.addAll(createProductBatch("Realme GT 5 Pro", 499.99, 20, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 10), createVariation(Color.white, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1592286927505-b1e5d1dd3d2e?w=400"));
        products.addAll(createProductBatch("Nothing Phone 2", 599.99, 12, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 6), createVariation(Color.black, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400"));

        // More Laptops
        products.addAll(createProductBatch("ASUS ROG Strix G16", 1599.99, 6, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400"));
        products.addAll(createProductBatch("Acer Swift 3", 799.99, 12, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 6), createVariation(Color.black, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=400"));
        products.addAll(createProductBatch("MSI Stealth 16", 1799.99, 5, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400"));
        products.addAll(createProductBatch("HP Pavilion 15", 649.99, 15, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 8), createVariation(Color.black, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1544731612-de7f96afe05f?w=400"));

        // More Headphones
        products.addAll(createProductBatch("JBL Tune 770NC", 99.99, 25, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 13), createVariation(Color.white, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400"));
        products.addAll(createProductBatch("Sennheiser HD 660S", 499.99, 8, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 8)
        ), "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400"));
        products.addAll(createProductBatch("Beats Studio Pro", 349.99, 15, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 8), createVariation(Color.blue, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400"));

        // More Smart Watches
        products.addAll(createProductBatch("Garmin Venu 3", 449.99, 10, subCategoryMap.get("Smart Watches"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 5), createVariation(Color.silver, Size.MEDIUM, 5)
        ), "https://images.unsplash.com/photo-1546868871-af0de0ae72be?w=400"));
        products.addAll(createProductBatch("Fitbit Sense 2", 299.99, 15, subCategoryMap.get("Smart Watches"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 8), createVariation(Color.white, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1579586337278-3befd40cc1c7?w=400"));

        // More Cameras
        products.addAll(createProductBatch("Nikon Z6 III", 1999.99, 4, subCategoryMap.get("Cameras"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 4)
        ), "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400"));
        products.addAll(createProductBatch("Sony A7 IV", 2499.99, 3, subCategoryMap.get("Cameras"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 3)
        ), "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400"));
        products.addAll(createProductBatch("GoPro Hero 12", 399.99, 12, subCategoryMap.get("Cameras"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400"));

        // More Tablets
        products.addAll(createProductBatch("Samsung Galaxy Tab S9", 799.99, 8, subCategoryMap.get("Tablets"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 4), createVariation(Color.white, Size.NO_SIZE, 4)
        ), "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400"));
        products.addAll(createProductBatch("iPad Mini 6", 499.99, 10, subCategoryMap.get("Tablets"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 5), createVariation(Color.white, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400"));
        products.addAll(createProductBatch("Microsoft Surface Pro 9", 999.99, 6, subCategoryMap.get("Tablets"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 3), createVariation(Color.white, Size.NO_SIZE, 3)
        ), "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400"));

        // More Men T-Shirts
        products.addAll(createProductBatch("V-Neck Casual Tee", 19.99, 45, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.black, Size.SMALL, 9), createVariation(Color.white, Size.MEDIUM, 9),
            createVariation(Color.blue, Size.LARGE, 9), createVariation(Color.red, Size.MEDIUM, 9),
            createVariation(Color.green, Size.LARGE, 9)
        ), "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400"));
        products.addAll(createProductBatch("Striped T-Shirt", 24.99, 35, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.blue, Size.MEDIUM, 10), createVariation(Color.white, Size.LARGE, 10),
            createVariation(Color.black, Size.SMALL, 15)
        ), "https://images.unsplash.com/photo-1503341504253-dff4835c56b7?w=400"));
        products.addAll(createProductBatch("Henley Shirt Long Sleeve", 34.99, 25, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.brown, Size.MEDIUM, 8), createVariation(Color.blue, Size.LARGE, 8),
            createVariation(Color.black, Size.MEDIUM, 9)
        ), "https://images.unsplash.com/photo-1586790170083-2f9ceadc732d?w=400"));

        // More Women Dresses
        products.addAll(createProductBatch("Bohemian Maxi Dress", 64.99, 18, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.pink, Size.SMALL, 6), createVariation(Color.blue, Size.MEDIUM, 6),
            createVariation(Color.green, Size.LARGE, 6)
        ), "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=400"));
        products.addAll(createProductBatch("Wrap Dress Floral", 54.99, 22, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.red, Size.SMALL, 7), createVariation(Color.yellow, Size.MEDIUM, 7),
            createVariation(Color.purple, Size.LARGE, 8)
        ), "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400"));
        products.addAll(createProductBatch("Pencil Dress Office", 69.99, 15, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.black, Size.SMALL, 5), createVariation(Color.navy, Size.MEDIUM, 5),
            createVariation(Color.gray, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1566174053879-31528523f8ae?w=400"));

        // More Shoes
        products.addAll(createProductBatch("New Balance 574", 89.99, 25, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.gray, Size.MEDIUM, 8), createVariation(Color.blue, Size.LARGE, 8),
            createVariation(Color.black, Size.SMALL, 9)
        ), "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=400"));
        products.addAll(createProductBatch("Converse Chuck Taylor", 64.99, 30, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 10), createVariation(Color.white, Size.LARGE, 10),
            createVariation(Color.red, Size.SMALL, 10)
        ), "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=400"));
        products.addAll(createProductBatch("Vans Old Skool", 74.99, 22, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 8), createVariation(Color.white, Size.LARGE, 7),
            createVariation(Color.navy, Size.SMALL, 7)
        ), "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400"));

        // More Jackets
        products.addAll(createProductBatch("Windbreaker Jacket", 79.99, 18, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 6), createVariation(Color.blue, Size.LARGE, 6),
            createVariation(Color.red, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400"));
        products.addAll(createProductBatch("Puffer Winter Jacket", 149.99, 12, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 4), createVariation(Color.navy, Size.LARGE, 4),
            createVariation(Color.green, Size.EXTRA_LARGE, 4)
        ), "https://images.unsplash.com/photo-1576995853123-5a10305d93c0?w=400"));
        products.addAll(createProductBatch("Blazer Formal Suit", 179.99, 10, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 3), createVariation(Color.navy, Size.LARGE, 3),
            createVariation(Color.gray, Size.MEDIUM, 4)
        ), "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400"));

        // More Accessories
        products.addAll(createProductBatch("Leather Belt Classic", 29.99, 40, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 15), createVariation(Color.brown, Size.LARGE, 15),
            createVariation(Color.brown, Size.SMALL, 10)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));
        products.addAll(createProductBatch("Sunglasses Aviator", 49.99, 30, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15), createVariation(Color.gold, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));
        products.addAll(createProductBatch("Wool Scarf Winter", 24.99, 35, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.gray, Size.NO_SIZE, 12), createVariation(Color.red, Size.NO_SIZE, 12),
            createVariation(Color.blue, Size.NO_SIZE, 11)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));
        products.addAll(createProductBatch("Baseball Cap", 19.99, 50, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15), createVariation(Color.white, Size.NO_SIZE, 15),
            createVariation(Color.navy, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));

        // More Cookware
        products.addAll(createProductBatch("Cast Iron Skillet 12 inch", 49.99, 20, subCategoryMap.get("Cookware"), Set.of(
            createVariation(Color.black, Size.LARGE, 10), createVariation(Color.black, Size.MEDIUM, 10)
        ), "https://images.unsplash.com/photo-1556909114-44e3e70034e2?w=400"));
        products.addAll(createProductBatch("Ceramic Knife Set 6pc", 69.99, 15, subCategoryMap.get("Cookware"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1585515320310-259814833e62?w=400"));
        products.addAll(createProductBatch("Silicone Cooking Utensils", 24.99, 35, subCategoryMap.get("Cookware"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 18), createVariation(Color.gray, Size.NO_SIZE, 17)
        ), "https://images.unsplash.com/photo-1556909114-44e3e70034e2?w=400"));

        // More Kitchen Appliances
        products.addAll(createProductBatch("Instant Pot 6Qt", 89.99, 18, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 9), createVariation(Color.silver, Size.NO_SIZE, 9)
        ), "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400"));
        products.addAll(createProductBatch("Air Fryer 5.5Qt", 119.99, 14, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 7), createVariation(Color.red, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400"));
        products.addAll(createProductBatch("Coffee Maker Drip", 59.99, 22, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 11), createVariation(Color.silver, Size.NO_SIZE, 11)
        ), "https://images.unsplash.com/photo-1585515320310-259814833e62?w=400"));
        products.addAll(createProductBatch("Electric Kettle 1.7L", 34.99, 28, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 14), createVariation(Color.black, Size.NO_SIZE, 14)
        ), "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400"));

        // More Furniture
        products.addAll(createProductBatch("Office Desk Chair", 249.99, 8, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 4), createVariation(Color.gray, Size.LARGE, 4)
        ), "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400"));
        products.addAll(createProductBatch("Bookshelf 5-Tier", 129.99, 10, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.brown, Size.LARGE, 5), createVariation(Color.white, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1617806118233-18e1de247200?w=400"));
        products.addAll(createProductBatch("TV Stand Modern", 199.99, 6, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.black, Size.LARGE, 3), createVariation(Color.brown, Size.EXTRA_LARGE, 3)
        ), "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400"));

        // More Bedding
        products.addAll(createProductBatch("Down Comforter Queen", 99.99, 15, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.white, Size.LARGE, 8), createVariation(Color.gray, Size.EXTRA_LARGE, 7)
        ), "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400"));
        products.addAll(createProductBatch("Bath Towel Set 6pc", 34.99, 30, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 10), createVariation(Color.gray, Size.NO_SIZE, 10),
            createVariation(Color.blue, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400"));

        // More Fiction Books
        products.addAll(createProductBatch("Harry Potter Complete Set", 49.99, 20, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400"));
        products.addAll(createProductBatch("Dune Sci-Fi Novel", 16.99, 30, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400"));
        products.addAll(createProductBatch("The Hobbit Classic", 13.99, 35, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1541963463532-d68292c34b19?w=400"));

        // More Non-Fiction Books
        products.addAll(createProductBatch("Atomic Habits", 15.99, 40, subCategoryMap.get("Non-Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400"));
        products.addAll(createProductBatch("Thinking Fast and Slow", 17.99, 25, subCategoryMap.get("Non-Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1589829085413-56de8ae18c73?w=400"));
        products.addAll(createProductBatch("Sapiens Brief History", 19.99, 28, subCategoryMap.get("Non-Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 28)
        ), "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400"));

        // More Children Books
        products.addAll(createProductBatch("Dr. Seuss Collection", 29.99, 25, subCategoryMap.get("Children Books"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=400"));
        products.addAll(createProductBatch("Peppa Pig Activity Book", 9.99, 40, subCategoryMap.get("Children Books"), Set.of(
            createVariation(Color.pink, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=400"));

        // More Fitness Equipment
        products.addAll(createProductBatch("Kettlebell 16kg", 44.99, 20, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1583454110551-21f2fa2afe68?w=400"));
        products.addAll(createProductBatch("Foam Roller", 19.99, 35, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 18), createVariation(Color.black, Size.NO_SIZE, 17)
        ), "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400"));
        products.addAll(createProductBatch("Jump Rope Speed", 12.99, 45, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 15), createVariation(Color.black, Size.NO_SIZE, 15),
            createVariation(Color.blue, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1598289431512-b97b0917affc?w=400"));

        // More Outdoor Sports
        products.addAll(createProductBatch("Sleeping Bag Winter", 79.99, 12, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 6), createVariation(Color.red, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=400"));
        products.addAll(createProductBatch("Trekking Poles Pair", 39.99, 20, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10), createVariation(Color.silver, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400"));
        products.addAll(createProductBatch("Water Bottle 1L Insulated", 24.99, 40, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 13), createVariation(Color.black, Size.NO_SIZE, 13),
            createVariation(Color.green, Size.NO_SIZE, 14)
        ), "https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=400"));

        // More Sports Apparel
        products.addAll(createProductBatch("Basketball Shorts", 29.99, 30, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 10), createVariation(Color.red, Size.LARGE, 10),
            createVariation(Color.white, Size.SMALL, 10)
        ), "https://images.unsplash.com/photo-1560762484-515a5695e669?w=400"));
        products.addAll(createProductBatch("Swim Trunks", 24.99, 35, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.blue, Size.MEDIUM, 12), createVariation(Color.black, Size.LARGE, 12),
            createVariation(Color.red, Size.SMALL, 11)
        ), "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400"));

        // More Skincare
        products.addAll(createProductBatch("Retinol Night Cream", 39.99, 25, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400"));
        products.addAll(createProductBatch("Clay Face Mask", 18.99, 40, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 20), createVariation(Color.white, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400"));
        products.addAll(createProductBatch("Eye Cream Anti-Aging", 29.99, 30, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400"));

        // More Makeup
        products.addAll(createProductBatch("Nail Polish Set 12pc", 19.99, 35, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 12), createVariation(Color.pink, Size.NO_SIZE, 12),
            createVariation(Color.purple, Size.NO_SIZE, 11)
        ), "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400"));
        products.addAll(createProductBatch("Blush Palette 6 Colors", 22.99, 28, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.pink, Size.NO_SIZE, 28)
        ), "https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400"));

        // More Hair Care
        products.addAll(createProductBatch("Conditioner Moisturizing 500ml", 14.99, 35, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.purple, Size.NO_SIZE, 18), createVariation(Color.green, Size.NO_SIZE, 17)
        ), "https://images.unsplash.com/photo-1585232350437-e0f4810244cb?w=400"));
        products.addAll(createProductBatch("Hair Oil Argan 100ml", 19.99, 30, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.gold, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1522338242992-e1a54571a9f7?w=400"));

        // More Action Figures
        products.addAll(createProductBatch("Iron Man Figure", 34.99, 18, subCategoryMap.get("Action Figures"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 9), createVariation(Color.gold, Size.NO_SIZE, 9)
        ), "https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=400"));
        products.addAll(createProductBatch("Star Wars Darth Vader", 29.99, 22, subCategoryMap.get("Action Figures"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 22)
        ), "https://images.unsplash.com/photo-1604654893657-dbb34484aa57?w=400"));

        // More Board Games
        products.addAll(createProductBatch("Scattergories", 19.99, 25, subCategoryMap.get("Board Games"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400"));
        products.addAll(createProductBatch("Risk Strategy Game", 34.99, 15, subCategoryMap.get("Board Games"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400"));
        products.addAll(createProductBatch("Jenga Classic", 14.99, 30, subCategoryMap.get("Board Games"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400"));

        // More Educational Toys
        products.addAll(createProductBatch("Robot Building Kit", 59.99, 12, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1596461404969-9ae70f2830c1?w=400"));
        products.addAll(createProductBatch("Microscope Kids", 39.99, 18, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 18)
        ), "https://images.unsplash.com/photo-1530099486328-e021101a494a?w=400"));

        // More Snacks
        products.addAll(createProductBatch("Trail Mix Energy", 8.99, 60, subCategoryMap.get("Snacks"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 60)
        ), "https://images.unsplash.com/photo-1599490659213-e2b9527bd087?w=400"));
        products.addAll(createProductBatch("Protein Bars 12 Pack", 24.99, 30, subCategoryMap.get("Snacks"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1560518883-ce4907543506?w=400"));

        // More Beverages
        products.addAll(createProductBatch("Sparkling Water 12 Pack", 6.99, 50, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 50)
        ), "https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400"));
        products.addAll(createProductBatch("Matcha Green Tea Powder", 14.99, 25, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1495474472283-4d777fe9246d?w=400"));

        // More Organic Food
        products.addAll(createProductBatch("Organic Oats 1kg", 7.99, 40, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400"));
        products.addAll(createProductBatch("Coconut Oil Virgin 500ml", 12.99, 25, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400"));
        products.addAll(createProductBatch("Organic Chia Seeds 500g", 9.99, 30, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400"));

        // Even more Smartphones
        products.addAll(createProductBatch("OPPO Find X6", 749.99, 10, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 5), createVariation(Color.green, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1592286927505-b1e5d1dd3d2e?w=400"));
        products.addAll(createProductBatch("Honor Magic 6", 699.99, 12, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 6), createVariation(Color.black, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400"));

        // Even more Laptops
        products.addAll(createProductBatch("Razer Blade 15", 2199.99, 4, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 4)
        ), "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400"));
        products.addAll(createProductBatch("Dell Inspiron 14", 549.99, 18, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 9), createVariation(Color.silver, Size.NO_SIZE, 9)
        ), "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=400"));

        // Even more Headphones
        products.addAll(createProductBatch("Audio-Technica ATH-M50x", 149.99, 18, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 18)
        ), "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400"));
        products.addAll(createProductBatch("Marshall Major IV", 129.99, 14, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 7), createVariation(Color.brown, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400"));

        // Even more Men T-Shirts
        products.addAll(createProductBatch("Oversized Streetwear Tee", 29.99, 40, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.black, Size.LARGE, 10), createVariation(Color.white, Size.EXTRA_LARGE, 10),
            createVariation(Color.gray, Size.MEDIUM, 10), createVariation(Color.beige, Size.LARGE, 10)
        ), "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400"));
        products.addAll(createProductBatch("Ringer Tee Retro", 17.99, 35, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.navy, Size.MEDIUM, 10), createVariation(Color.red, Size.LARGE, 10),
            createVariation(Color.white, Size.SMALL, 15)
        ), "https://images.unsplash.com/photo-1503341504253-dff4835c56b7?w=400"));

        // Even more Women Dresses
        products.addAll(createProductBatch("Slip Dress Satin", 44.99, 20, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.black, Size.SMALL, 5), createVariation(Color.emerald, Size.MEDIUM, 5),
            createVariation(Color.pink, Size.LARGE, 5), createVariation(Color.navy, Size.MEDIUM, 5)
        ), "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400"));
        products.addAll(createProductBatch("Shirt Dress Casual", 39.99, 25, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.white, Size.SMALL, 8), createVariation(Color.blue, Size.MEDIUM, 8),
            createVariation(Color.stripe, Size.LARGE, 9)
        ), "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=400"));

        // Even more Shoes
        products.addAll(createProductBatch("Timberland Boots", 139.99, 15, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.brown, Size.MEDIUM, 5), createVariation(Color.brown, Size.LARGE, 5),
            createVariation(Color.black, Size.LARGE, 5)
        ), "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=400"));
        products.addAll(createProductBatch("Birkenstock Sandals", 99.99, 20, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.brown, Size.MEDIUM, 7), createVariation(Color.black, Size.LARGE, 7),
            createVariation(Color.tan, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400"));

        // Even more Jackets
        products.addAll(createProductBatch("Hoodie Zip-Up", 59.99, 25, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 8), createVariation(Color.gray, Size.LARGE, 8),
            createVariation(Color.navy, Size.SMALL, 9)
        ), "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400"));
        products.addAll(createProductBatch("Vest Puffer Sleeveless", 69.99, 18, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 6), createVariation(Color.green, Size.LARGE, 6),
            createVariation(Color.navy, Size.EXTRA_LARGE, 6)
        ), "https://images.unsplash.com/photo-1576995853123-5a10305d93c0?w=400"));

        // Even more Accessories
        products.addAll(createProductBatch("Watch Leather Strap", 89.99, 20, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10), createVariation(Color.brown, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));
        products.addAll(createProductBatch("Wallet Bifold Leather", 34.99, 30, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15), createVariation(Color.brown, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));

        // Even more Kitchen Appliances
        products.addAll(createProductBatch("Blender Smoothie 600W", 44.99, 20, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10), createVariation(Color.red, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400"));
        products.addAll(createProductBatch("Rice Cooker 3L", 39.99, 25, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 13), createVariation(Color.silver, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1585515320310-259814833e62?w=400"));

        // Even more Furniture
        products.addAll(createProductBatch("Nightstand 2-Drawer", 79.99, 12, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 6), createVariation(Color.brown, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400"));
        products.addAll(createProductBatch("Floor Lamp Modern", 59.99, 15, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 8), createVariation(Color.gold, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1617806118233-18e1de247200?w=400"));

        // Even more Bedding
        products.addAll(createProductBatch("Quilt Cover Set King", 69.99, 12, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.gray, Size.EXTRA_LARGE, 6), createVariation(Color.blue, Size.EXTRA_LARGE, 6)
        ), "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400"));
        products.addAll(createProductBatch("Throw Blanket Fleece", 24.99, 35, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.gray, Size.NO_SIZE, 12), createVariation(Color.pink, Size.NO_SIZE, 12),
            createVariation(Color.blue, Size.NO_SIZE, 11)
        ), "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400"));

        // Even more Fitness Equipment
        products.addAll(createProductBatch("Ab Roller Wheel", 14.99, 40, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1583454110551-21f2fa2afe68?w=400"));
        products.addAll(createProductBatch("Exercise Ball 65cm", 19.99, 30, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 15), createVariation(Color.black, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400"));

        // Even more Outdoor Sports
        products.addAll(createProductBatch("Headlamp LED Rechargeable", 19.99, 35, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 18), createVariation(Color.blue, Size.NO_SIZE, 17)
        ), "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=400"));
        products.addAll(createProductBatch("Cooler Bag 20L", 29.99, 25, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 13), createVariation(Color.black, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400"));

        // Even more Sports Apparel
        products.addAll(createProductBatch("Gym Tank Top", 19.99, 40, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 10), createVariation(Color.white, Size.LARGE, 10),
            createVariation(Color.gray, Size.SMALL, 10), createVariation(Color.red, Size.MEDIUM, 10)
        ), "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400"));
        products.addAll(createProductBatch("Sports Socks 6 Pack", 14.99, 50, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 25), createVariation(Color.black, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1560762484-515a5695e669?w=400"));

        // Even more Skincare
        products.addAll(createProductBatch("Exfoliating Scrub", 16.99, 35, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 18), createVariation(Color.pink, Size.NO_SIZE, 17)
        ), "https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400"));
        products.addAll(createProductBatch("Toner Hydrating 200ml", 22.99, 30, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400"));

        // Even more Makeup
        products.addAll(createProductBatch("Contra Gel Waterproof", 14.99, 40, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400"));
        products.addAll(createProductBatch("Highlighter Palette", 18.99, 25, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.gold, Size.NO_SIZE, 13), createVariation(Color.rose, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400"));

        // Even more Hair Care
        products.addAll(createProductBatch("Hair Mask Deep Repair", 12.99, 30, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.purple, Size.NO_SIZE, 15), createVariation(Color.white, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1522338242992-e1a54571a9f7?w=400"));
        products.addAll(createProductBatch("Dry Shampoo Spray", 9.99, 40, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1585232350437-e0f4810244cb?w=400"));

        // Even more Board Games
        products.addAll(createProductBatch("Clue Mystery Game", 24.99, 18, subCategoryMap.get("Board Games"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 18)
        ), "https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400"));
        products.addAll(createProductBatch("Uno Card Game", 9.99, 40, subCategoryMap.get("Board Games"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400"));

        // Even more Educational Toys
        products.addAll(createProductBatch("Coding Robot for Kids", 44.99, 15, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1596461404969-9ae70f2830c1?w=400"));
        products.addAll(createProductBatch("Globe Educational 10 inch", 24.99, 20, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1530099486328-e021101a494a?w=400"));

        // Even more Snacks
        products.addAll(createProductBatch("Granola Bars 24 Pack", 14.99, 35, subCategoryMap.get("Snacks"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1599490659213-e2b9527bd087?w=400"));

        // Even more Beverages
        products.addAll(createProductBatch("Protein Shake Chocolate", 24.99, 20, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1495474472283-4d777fe9246d?w=400"));

        // Even more Organic Food
        products.addAll(createProductBatch("Organic Turmeric Powder", 8.99, 35, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400"));

        // Final batch to ensure 300+ products
        products.addAll(createProductBatch("Wireless Charger Pad", 29.99, 30, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15), createVariation(Color.white, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1586953208448-b95a79798f07?w=400"));
        products.addAll(createProductBatch("USB-C Hub 7-in-1", 49.99, 20, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10), createVariation(Color.silver, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1625842268584-8f329324b771?w=400"));
        products.addAll(createProductBatch("Phone Case Clear", 14.99, 50, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 50)
        ), "https://images.unsplash.com/photo-1601784551446-20c9e07cdbba?w=400"));
        products.addAll(createProductBatch("Webcam HD 1080p", 59.99, 15, subCategoryMap.get("Cameras"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1587826080692-f439cd0b70da?w=400"));
        products.addAll(createProductBatch("Portable Speaker Bluetooth", 39.99, 25, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 13), createVariation(Color.blue, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400"));

        // Extra products across all subcategories to reach 300+
        // Smartphones extras
        products.addAll(createProductBatch("Screen Protector 3-Pack", 9.99, 60, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 60)
        ), "https://images.unsplash.com/photo-1601784551446-20c9e07cdbba?w=400"));
        products.addAll(createProductBatch("Power Bank 20000mAh", 34.99, 25, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 13), createVariation(Color.white, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1609091839311-d5365f9ff1d5?w=400"));
        products.addAll(createProductBatch("Phone Ring Holder", 7.99, 50, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 17), createVariation(Color.gold, Size.NO_SIZE, 17),
            createVariation(Color.silver, Size.NO_SIZE, 16)
        ), "https://images.unsplash.com/photo-1601784551446-20c9e07cdbba?w=400"));

        // Laptops extras
        products.addAll(createProductBatch("Laptop Sleeve 15 inch", 24.99, 30, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15), createVariation(Color.gray, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1625842268584-8f329324b771?w=400"));
        products.addAll(createProductBatch("Wireless Mouse Ergonomic", 19.99, 35, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 18), createVariation(Color.white, Size.NO_SIZE, 17)
        ), "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400"));
        products.addAll(createProductBatch("Mechanical Keyboard RGB", 79.99, 15, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400"));

        // Tablets extras
        products.addAll(createProductBatch("Tablet Stylus Pen", 29.99, 25, subCategoryMap.get("Tablets"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 13), createVariation(Color.white, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400"));
        products.addAll(createProductBatch("Tablet Case Folio", 19.99, 30, subCategoryMap.get("Tablets"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15), createVariation(Color.blue, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400"));

        // Cameras extras
        products.addAll(createProductBatch("Camera Tripod Aluminum", 39.99, 18, subCategoryMap.get("Cameras"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 18)
        ), "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400"));
        products.addAll(createProductBatch("SD Card 128GB", 19.99, 40, subCategoryMap.get("Cameras"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1599669454699-24889362a444?w=400"));

        // Men T-Shirts extras
        products.addAll(createProductBatch("Long Sleeve Thermal Tee", 24.99, 30, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.gray, Size.MEDIUM, 10), createVariation(Color.black, Size.LARGE, 10),
            createVariation(Color.navy, Size.SMALL, 10)
        ), "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400"));
        products.addAll(createProductBatch("Compression Shirt Athletic", 22.99, 35, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 12), createVariation(Color.blue, Size.LARGE, 12),
            createVariation(Color.red, Size.SMALL, 11)
        ), "https://images.unsplash.com/photo-1586790170083-2f9ceadc732d?w=400"));

        // Women Dresses extras
        products.addAll(createProductBatch("Midi Skirt A-Line", 34.99, 22, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.black, Size.SMALL, 7), createVariation(Color.navy, Size.MEDIUM, 7),
            createVariation(Color.floral, Size.LARGE, 8)
        ), "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400"));
        products.addAll(createProductBatch("Blouse Chiffon", 29.99, 28, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.white, Size.SMALL, 9), createVariation(Color.pink, Size.MEDIUM, 9),
            createVariation(Color.blue, Size.LARGE, 10)
        ), "https://images.unsplash.com/photo-1566174053879-31528523f8ae?w=400"));

        // Shoes extras
        products.addAll(createProductBatch("Running Shoes Lightweight", 99.99, 20, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 7), createVariation(Color.blue, Size.LARGE, 7),
            createVariation(Color.red, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=400"));
        products.addAll(createProductBatch("Slip On Canvas Shoes", 39.99, 25, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 8), createVariation(Color.navy, Size.LARGE, 8),
            createVariation(Color.white, Size.SMALL, 9)
        ), "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400"));

        // Jackets extras
        products.addAll(createProductBatch("Rain Coat Waterproof", 89.99, 12, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.yellow, Size.MEDIUM, 4), createVariation(Color.black, Size.LARGE, 4),
            createVariation(Color.navy, Size.EXTRA_LARGE, 4)
        ), "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400"));

        // Accessories extras
        products.addAll(createProductBatch("Phone Stand Adjustable", 14.99, 40, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 20), createVariation(Color.silver, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));
        products.addAll(createProductBatch("Keychain Leather", 12.99, 45, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 23), createVariation(Color.black, Size.NO_SIZE, 22)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));

        // Cookware extras
        products.addAll(createProductBatch("Baking Sheet Set 3pc", 29.99, 25, subCategoryMap.get("Cookware"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1556909114-44e3e70034e2?w=400"));
        products.addAll(createProductBatch("Measuring Cups Stainless", 14.99, 35, subCategoryMap.get("Cookware"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1585515320310-259814833e62?w=400"));

        // Kitchen Appliances extras
        products.addAll(createProductBatch("Food Processor 8-Cup", 69.99, 15, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 8), createVariation(Color.black, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400"));
        products.addAll(createProductBatch("Hand Mixer 5-Speed", 34.99, 20, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 10), createVariation(Color.black, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1585515320310-259814833e62?w=400"));

        // Furniture extras
        products.addAll(createProductBatch("Storage Ottoman Bench", 89.99, 10, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.gray, Size.NO_SIZE, 5), createVariation(Color.brown, Size.NO_SIZE, 5)
        ), "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400"));
        products.addAll(createProductBatch("Wall Shelf Floating", 29.99, 20, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 10), createVariation(Color.brown, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1617806118233-18e1de247200?w=400"));

        // Bedding extras
        products.addAll(createProductBatch("Pillow Protector 2-Pack", 19.99, 30, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400"));

        // Fitness Equipment extras
        products.addAll(createProductBatch("Ankle Weights 5lb Pair", 24.99, 25, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1583454110551-21f2fa2afe68?w=400"));
        products.addAll(createProductBatch("Push Up Bars", 19.99, 30, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400"));

        // Outdoor Sports extras
        products.addAll(createProductBatch("Dry Bag 10L Waterproof", 19.99, 30, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.orange, Size.NO_SIZE, 15), createVariation(Color.blue, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=400"));

        // Sports Apparel extras
        products.addAll(createProductBatch("Yoga Pants High Waist", 34.99, 25, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.black, Size.SMALL, 8), createVariation(Color.purple, Size.MEDIUM, 8),
            createVariation(Color.navy, Size.LARGE, 9)
        ), "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400"));

        // Skincare extras
        products.addAll(createProductBatch("Lip Balm Set 4-Pack", 9.99, 50, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.pink, Size.NO_SIZE, 25), createVariation(Color.red, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400"));

        // Makeup extras
        products.addAll(createProductBatch("Makeup Brush Set 12pc", 24.99, 20, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400"));

        // Hair Care extras
        products.addAll(createProductBatch("Hair Tie Set 50pc", 6.99, 60, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 30), createVariation(Color.pink, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1522338242992-e1a54571a9f7?w=400"));

        // Action Figures extras
        products.addAll(createProductBatch("Captain America Figure", 29.99, 18, subCategoryMap.get("Action Figures"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 9), createVariation(Color.red, Size.NO_SIZE, 9)
        ), "https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=400"));

        // Board Games extras
        products.addAll(createProductBatch("Connect 4 Classic", 14.99, 25, subCategoryMap.get("Board Games"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400"));

        // Educational Toys extras
        products.addAll(createProductBatch("Magnetic Tiles 100pc", 39.99, 15, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 8), createVariation(Color.blue, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1596461404969-9ae70f2830c1?w=400"));

        // Snacks extras
        products.addAll(createProductBatch("Rice Cakes Pack", 5.99, 50, subCategoryMap.get("Snacks"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 50)
        ), "https://images.unsplash.com/photo-1599490659213-e2b9527bd087?w=400"));

        // Beverages extras
        products.addAll(createProductBatch("Iced Tea Peach 2L", 3.99, 40, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400"));

        // Organic Food extras
        products.addAll(createProductBatch("Organic Almonds 500g", 11.99, 25, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400"));
        products.addAll(createProductBatch("Organic Peanut Butter 400g", 8.99, 30, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=400"));
        products.addAll(createProductBatch("Organic Brown Rice 1kg", 6.99, 35, subCategoryMap.get("Organic Food"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400"));

        // More Smartphones
        products.addAll(createProductBatch("Samsung Galaxy Buds", 129.99, 20, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10), createVariation(Color.white, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400"));
        products.addAll(createProductBatch("Phone Tripod Mount", 19.99, 30, subCategoryMap.get("Smartphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1586953208448-b95a79798f07?w=400"));

        // More Laptops
        products.addAll(createProductBatch("Laptop Stand Adjustable", 39.99, 18, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 9), createVariation(Color.black, Size.NO_SIZE, 9)
        ), "https://images.unsplash.com/photo-1625842268584-8f329324b771?w=400"));

        // More Headphones
        products.addAll(createProductBatch("Wired Earphones In-Ear", 9.99, 50, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 25), createVariation(Color.white, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400"));

        // More Men T-Shirts
        products.addAll(createProductBatch("Muscle Fit T-Shirt", 21.99, 30, subCategoryMap.get("Men T-Shirts"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 10), createVariation(Color.navy, Size.LARGE, 10),
            createVariation(Color.gray, Size.SMALL, 10)
        ), "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400"));

        // More Women Dresses
        products.addAll(createProductBatch("Jumpsuit Wide Leg", 54.99, 18, subCategoryMap.get("Women Dresses"), Set.of(
            createVariation(Color.black, Size.SMALL, 6), createVariation(Color.navy, Size.MEDIUM, 6),
            createVariation(Color.green, Size.LARGE, 6)
        ), "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400"));

        // More Shoes
        products.addAll(createProductBatch("Hiking Boots Waterproof", 129.99, 12, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.brown, Size.MEDIUM, 4), createVariation(Color.brown, Size.LARGE, 4),
            createVariation(Color.black, Size.LARGE, 4)
        ), "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=400"));

        // More Jackets
        products.addAll(createProductBatch("Cardigan Knit Sweater", 49.99, 20, subCategoryMap.get("Jackets"), Set.of(
            createVariation(Color.beige, Size.MEDIUM, 7), createVariation(Color.gray, Size.LARGE, 7),
            createVariation(Color.black, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400"));

        // More Accessories
        products.addAll(createProductBatch("Crossbody Bag Small", 39.99, 22, subCategoryMap.get("Accessories"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 11), createVariation(Color.brown, Size.NO_SIZE, 11)
        ), "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400"));

        // More Cookware
        products.addAll(createProductBatch("Wok 14 inch Carbon Steel", 34.99, 18, subCategoryMap.get("Cookware"), Set.of(
            createVariation(Color.black, Size.LARGE, 18)
        ), "https://images.unsplash.com/photo-1556909114-44e3e70034e2?w=400"));

        // More Kitchen Appliances
        products.addAll(createProductBatch("Toaster Oven 4-Slice", 59.99, 15, subCategoryMap.get("Kitchen Appliances"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 8), createVariation(Color.black, Size.NO_SIZE, 7)
        ), "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400"));

        // More Furniture
        products.addAll(createProductBatch("Desk Organizer Set", 24.99, 25, subCategoryMap.get("Furniture"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 13), createVariation(Color.white, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400"));

        // More Bedding
        products.addAll(createProductBatch("Duvet Cover Queen 3pc", 49.99, 15, subCategoryMap.get("Bedding"), Set.of(
            createVariation(Color.gray, Size.LARGE, 8), createVariation(Color.white, Size.EXTRA_LARGE, 7)
        ), "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400"));

        // More Fitness Equipment
        products.addAll(createProductBatch("Battle Rope 1.5 inch", 49.99, 12, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1583454110551-21f2fa2afe68?w=400"));

        // More Outdoor Sports
        products.addAll(createProductBatch("Bike Helmet Adult", 34.99, 20, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 7), createVariation(Color.red, Size.LARGE, 7),
            createVariation(Color.blue, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1551698618-1dfe5d97d256?w=400"));

        // More Sports Apparel
        products.addAll(createProductBatch("Sports Bra Medium Support", 24.99, 30, subCategoryMap.get("Sports Apparel"), Set.of(
            createVariation(Color.black, Size.SMALL, 10), createVariation(Color.pink, Size.MEDIUM, 10),
            createVariation(Color.purple, Size.LARGE, 10)
        ), "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400"));

        // More Skincare
        products.addAll(createProductBatch("Micellar Water 400ml", 11.99, 40, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.white, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400"));

        // More Makeup
        products.addAll(createProductBatch("BB Cream SPF 15", 16.99, 30, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 15), createVariation(Color.beige, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400"));

        // More Hair Care
        products.addAll(createProductBatch("Hair Clips Set 20pc", 7.99, 50, subCategoryMap.get("Hair Care"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 25), createVariation(Color.pink, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1522338242992-e1a54571a9f7?w=400"));

        // More Action Figures
        products.addAll(createProductBatch("Transformers Optimus Prime", 39.99, 12, subCategoryMap.get("Action Figures"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 6), createVariation(Color.blue, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=400"));

        // More Board Games
        products.addAll(createProductBatch("Scrabble Classic", 29.99, 15, subCategoryMap.get("Board Games"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1610890719802-9642c6f22cc7?w=400"));

        // More Educational Toys
        products.addAll(createProductBatch("Play-Doh 10 Pack", 9.99, 40, subCategoryMap.get("Educational Toys"), Set.of(
            createVariation(Color.red, Size.NO_SIZE, 20), createVariation(Color.blue, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1596461404969-9ae70f2830c1?w=400"));

        // More Snacks
        products.addAll(createProductBatch("Beef Jerky 100g", 6.99, 45, subCategoryMap.get("Snacks"), Set.of(
            createVariation(Color.brown, Size.NO_SIZE, 45)
        ), "https://images.unsplash.com/photo-1599490659213-e2b9527bd087?w=400"));

        // More Beverages
        products.addAll(createProductBatch("Energy Drink 4-Pack", 7.99, 35, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400"));
        products.addAll(createProductBatch("Coconut Water 1L", 4.99, 30, subCategoryMap.get("Beverages"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400"));

        // More Non-Fiction Books
        products.addAll(createProductBatch("Educated Memoir", 14.99, 25, subCategoryMap.get("Non-Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 25)
        ), "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400"));
        products.addAll(createProductBatch("Rich Dad Poor Dad", 13.99, 30, subCategoryMap.get("Non-Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 30)
        ), "https://images.unsplash.com/photo-1589829085413-56de8ae18c73?w=400"));

        // More Fiction Books
        products.addAll(createProductBatch("Gone Girl Thriller", 12.99, 28, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 28)
        ), "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400"));
        products.addAll(createProductBatch("The Alchemist Novel", 11.99, 32, subCategoryMap.get("Fiction"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 32)
        ), "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400"));

        // More Children Books
        products.addAll(createProductBatch("Cocomelon Storybook", 8.99, 35, subCategoryMap.get("Children Books"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=400"));

        // More Smart Watches
        products.addAll(createProductBatch("Amazfit GTR 4", 199.99, 12, subCategoryMap.get("Smart Watches"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 6), createVariation(Color.brown, Size.MEDIUM, 6)
        ), "https://images.unsplash.com/photo-1546868871-af0de0ae72be?w=400"));

        // More Tablets
        products.addAll(createProductBatch("Lenovo Tab M10", 179.99, 10, subCategoryMap.get("Tablets"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 10)
        ), "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400"));

        // More Cameras
        products.addAll(createProductBatch("Fujifilm X-T5", 1699.99, 3, subCategoryMap.get("Cameras"), Set.of(
            createVariation(Color.silver, Size.NO_SIZE, 3)
        ), "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400"));

        // More Laptops
        products.addAll(createProductBatch("ASUS VivoBook 15", 599.99, 12, subCategoryMap.get("Laptops"), Set.of(
            createVariation(Color.gray, Size.NO_SIZE, 6), createVariation(Color.black, Size.NO_SIZE, 6)
        ), "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400"));

        // More Headphones
        products.addAll(createProductBatch("Anker Soundcore Life Q30", 59.99, 20, subCategoryMap.get("Headphones"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 20)
        ), "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400"));

        // More Shoes
        products.addAll(createProductBatch("Skechers Memory Foam", 69.99, 18, subCategoryMap.get("Shoes"), Set.of(
            createVariation(Color.black, Size.MEDIUM, 6), createVariation(Color.white, Size.LARGE, 6),
            createVariation(Color.gray, Size.SMALL, 6)
        ), "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=400"));

        // More Fitness Equipment
        products.addAll(createProductBatch("Speed Parachute Running", 19.99, 25, subCategoryMap.get("Fitness Equipment"), Set.of(
            createVariation(Color.blue, Size.NO_SIZE, 13), createVariation(Color.red, Size.NO_SIZE, 12)
        ), "https://images.unsplash.com/photo-1598289431512-b97b0917affc?w=400"));

        // More Outdoor Sports
        products.addAll(createProductBatch("Compass Navigation", 12.99, 30, subCategoryMap.get("Outdoor Sports"), Set.of(
            createVariation(Color.black, Size.NO_SIZE, 15), createVariation(Color.orange, Size.NO_SIZE, 15)
        ), "https://images.unsplash.com/photo-1551698618-1dfe5d97d256?w=400"));

        // More Skincare
        products.addAll(createProductBatch("Aloe Vera Gel 200ml", 8.99, 40, subCategoryMap.get("Skincare"), Set.of(
            createVariation(Color.green, Size.NO_SIZE, 40)
        ), "https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400"));

        // More Makeup
        products.addAll(createProductBatch("Setting Spray Matte", 12.99, 35, subCategoryMap.get("Makeup"), Set.of(
            createVariation(Color.no_color, Size.NO_SIZE, 35)
        ), "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400"));

        productRepository.saveAll(products);
        log.info("Initialized {} products", products.size());
    }

    private List<Product> createProductBatch(String title, double price, int totalQty, SubCategory subCategory,
                                              Set<ProductVariation> variations, String imageUrl) {
        List<Product> result = new ArrayList<>();
        Product product = Product.builder()
            .productTitle(title)
            .price(price)
            .allQuantity(totalQty)
            .discountPercent(10.0)
            .discountedPrice(price * 0.9)
            .subCategory(subCategory)
            .variations(variations)
            .createdBy("system@ecommerce.com")
            .build();

        // Create image and link it to the product
        ProductImage image = ProductImage.builder()
            .url(imageUrl)
            .product(product)
            .build();
        product.setImages(List.of(image));

        // Set product reference in variations
        for (ProductVariation v : variations) {
            v.setProduct(product);
        }
        result.add(product);
        return result;
    }

    private ProductVariation createVariation(Color color, Size size, int quantity) {
        return ProductVariation.builder()
            .color(color)
            .size(size)
            .quantity(quantity)
            .img(null)
            .build();
    }

    private void initializeCoupons() {
        LocalDateTime now = LocalDateTime.now();
        List<Coupon> coupons = List.of(
            Coupon.builder()
                .code("WELCOME10")
                .description("10% off for new customers")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .minOrderAmount(new BigDecimal("50"))
                .maxDiscountAmount(new BigDecimal("50"))
                .usageLimit(100)
                .usedCount(0)
                .startDate(now.minusDays(1))
                .endDate(now.plusMonths(6))
                .isActive(true)
                .createdBy("system@ecommerce.com")
                .build(),
            Coupon.builder()
                .code("SAVE20")
                .description("20% off on orders over $100")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("20"))
                .minOrderAmount(new BigDecimal("100"))
                .maxDiscountAmount(new BigDecimal("100"))
                .usageLimit(50)
                .usedCount(0)
                .startDate(now.minusDays(1))
                .endDate(now.plusMonths(3))
                .isActive(true)
                .createdBy("system@ecommerce.com")
                .build(),
            Coupon.builder()
                .code("FLAT15")
                .description("$15 off on orders over $75")
                .discountType(Coupon.DiscountType.FIXED)
                .discountValue(new BigDecimal("15"))
                .minOrderAmount(new BigDecimal("75"))
                .maxDiscountAmount(null)
                .usageLimit(200)
                .usedCount(0)
                .startDate(now.minusDays(1))
                .endDate(now.plusMonths(12))
                .isActive(true)
                .createdBy("system@ecommerce.com")
                .build(),
            Coupon.builder()
                .code("FREESHIP")
                .description("Free shipping on orders over $30")
                .discountType(Coupon.DiscountType.FIXED)
                .discountValue(new BigDecimal("5"))
                .minOrderAmount(new BigDecimal("30"))
                .maxDiscountAmount(new BigDecimal("5"))
                .usageLimit(500)
                .usedCount(0)
                .startDate(now.minusDays(1))
                .endDate(now.plusMonths(6))
                .isActive(true)
                .createdBy("system@ecommerce.com")
                .build(),
            Coupon.builder()
                .code("SUMMER25")
                .description("25% off summer sale")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("25"))
                .minOrderAmount(new BigDecimal("150"))
                .maxDiscountAmount(new BigDecimal("200"))
                .usageLimit(30)
                .usedCount(0)
                .startDate(now.minusDays(1))
                .endDate(now.plusMonths(2))
                .isActive(true)
                .createdBy("system@ecommerce.com")
                .build()
        );
        couponRepository.saveAll(coupons);
        log.info("Initialized {} coupons", coupons.size());
    }

    private void initializeUsers() {
        if (userRepo.count() > 0) return;

        String encodedPassword = passwordEncoder.encode("Admin@123");

        List<User> users = new ArrayList<>();
        users.addAll(List.of(
            createUser("Admin", "User", "admin@ecommerce.com", "+1234567890", Role.ADMIN, encodedPassword),
            createUser("John", "Doe", "john@example.com", "+1234567891", Role.USER, encodedPassword),
            createUser("Jane", "Smith", "jane@example.com", "+1234567892", Role.USER, encodedPassword),
            createUser("Mohamed", "Ahmed", "mohamed@example.com", "+201234567890", Role.USER, encodedPassword),
            createUser("Seller", "One", "seller@ecommerce.com", "+1234567893", Role.SELLER, encodedPassword)
        ));

        // Add 30 more users
        String[][] moreUsers = {
            {"Alice", "Johnson", "alice@example.com"}, {"Bob", "Williams", "bob@example.com"},
            {"Carol", "Brown", "carol@example.com"}, {"David", "Jones", "david@example.com"},
            {"Emma", "Garcia", "emma@example.com"}, {"Frank", "Miller", "frank@example.com"},
            {"Grace", "Davis", "grace@example.com"}, {"Henry", "Rodriguez", "henry@example.com"},
            {"Ivy", "Martinez", "ivy@example.com"}, {"Jack", "Hernandez", "jack@example.com"},
            {"Karen", "Lopez", "karen@example.com"}, {"Leo", "Gonzalez", "leo@example.com"},
            {"Mia", "Wilson", "mia@example.com"}, {"Noah", "Anderson", "noah@example.com"},
            {"Olivia", "Thomas", "olivia@example.com"}, {"Paul", "Taylor", "paul@example.com"},
            {"Quinn", "Moore", "quinn@example.com"}, {"Rachel", "Jackson", "rachel@example.com"},
            {"Sam", "Martin", "sam@example.com"}, {"Tina", "Lee", "tina@example.com"},
            {"Uma", "Perez", "uma@example.com"}, {"Victor", "Thompson", "victor@example.com"},
            {"Wendy", "White", "wendy@example.com"}, {"Xavier", "Harris", "xavier@example.com"},
            {"Yara", "Clark", "yara@example.com"}, {"Zack", "Lewis", "zack@example.com"},
            {"Amira", "Hassan", "amira@example.com"}, {"Omar", "Ibrahim", "omar@example.com"},
            {"Sara", "Mohamed", "sara@example.com"}, {"Ali", "Khaled", "ali@example.com"}
        };
        for (int i = 0; i < moreUsers.length; i++) {
            users.add(createUser(moreUsers[i][0], moreUsers[i][1], moreUsers[i][2],
                "+1" + (900000000L + i), Role.USER, encodedPassword));
        }

        userRepo.saveAll(users);
        log.info("Initialized {} users", users.size());
    }

    private User createUser(String firstname, String lastname, String email, String phone, Role role, String password) {
        User user = User.builder()
            .firstname(firstname)
            .lastname(lastname)
            .email(email)
            .password(password)
            .phone(phone)
            .role(role)
            .authProvider(AuthProvider.EMAIL)
            .needsToSetPassword(false)
            .createdBy("system")
            .build();

        AccountStatus accountStatus = AccountStatus.builder()
            .user(user)
            .accountNonExpired(true)
            .accountNonLocked(true)
            .credentialsNonExpired(true)
            .build();
        user.setAccountStatus(accountStatus);

        EmailVerification emailVerification = EmailVerification.builder()
            .user(user)
            .verificationToken(UUID.randomUUID().toString())
            .verificationTokenExpiry(LocalDateTime.now().plusDays(365))
            .emailVerified(true)
            .build();
        user.setEmailVerification(emailVerification);

        return user;
    }

    private void initializeOrders() {
        List<User> allUsers = userRepo.findAll();
        List<Product> allProducts = productRepository.findAll();
        if (allUsers.isEmpty() || allProducts.isEmpty()) {
            log.warn("Skipping orders initialization: users or products not found");
            return;
        }

        Random random = new Random(42);
        List<Order> orders = new ArrayList<>();
        OrderStatus[] statuses = {OrderStatus.PENDING, OrderStatus.SHIPPED, OrderStatus.DELIVERED, OrderStatus.CANCELED};

        String[][] cities = {
            {"123 Main St", "New York", "NY", "10001", "USA"},
            {"456 Oak Ave", "Los Angeles", "CA", "90001", "USA"},
            {"789 Pine Rd", "Chicago", "IL", "60601", "USA"},
            {"321 Elm St", "Cairo", "Cairo", "11511", "Egypt"},
            {"654 Maple Dr", "London", "London", "SW1A", "UK"},
            {"987 Cedar Ln", "Berlin", "Berlin", "10115", "Germany"},
            {"147 Birch Way", "Tokyo", "Tokyo", "1000001", "Japan"},
            {"258 Walnut St", "Dubai", "Dubai", "00000", "UAE"}
        };

        for (int i = 0; i < 35; i++) {
            User user = allUsers.get((i % (allUsers.size() - 1)) + 1); // Skip admin at index 0
            String[] city = cities[i % cities.length];
            OrderStatus status = statuses[i % statuses.length];

            // Create 1-3 order items per order
            int itemCount = 1 + random.nextInt(3);
            List<OrderItem> orderItems = new ArrayList<>();
            double totalPrice = 0;

            for (int j = 0; j < itemCount; j++) {
                Product product = allProducts.get(random.nextInt(allProducts.size()));
                int qty = 1 + random.nextInt(3);
                double price = product.getPrice();

                OrderVariation orderVariation = OrderVariation.builder()
                    .productTitle(product.getProductTitle())
                    .productId(product.getId())
                    .imageUrl(product.getImages() != null && !product.getImages().isEmpty() ? product.getImages().get(0).getUrl() : null)
                    .discountedPrice(product.getDiscountedPrice())
                    .discountPercent(product.getDiscountPercent())
                    .price(price)
                    .color("Mixed")
                    .size("M")
                    .quantity(qty)
                    .build();

                OrderItem orderItem = OrderItem.builder()
                    .orderVariation(orderVariation)
                    .quantity(qty)
                    .price(price * qty)
                    .build();

                orderItems.add(orderItem);
                totalPrice += price * qty;
            }

            Address address = Address.builder()
                .street(city[0])
                .city(city[1])
                .state(city[2])
                .postalCode(city[3])
                .country(city[4])
                .build();

            PaymentInfo paymentInfo = PaymentInfo.builder()
                .cardHolderName(user.getFirstname() + " " + user.getLastname())
                .cardNumber("4111111111111111")
                .expirationDate(YearMonth.of(2027, 12))
                .cvv("123")
                .build();

            LocalDateTime orderDate = LocalDateTime.now().minusDays(30 - i);

            Order order = Order.builder()
                .user(user)
                .orderItems(orderItems)
                .totalPrice(totalPrice)
                .status(status)
                .paymentInfo(paymentInfo)
                .shippingAddress(address)
                .orderDate(orderDate)
                .deliveryDate(status == OrderStatus.DELIVERED ? orderDate.plusDays(5) : null)
                .build();

            // Set back-references
            for (OrderItem item : orderItems) {
                item.setOrder(order);
            }

            orders.add(order);
        }

        orderRepository.saveAll(orders);
        log.info("Initialized {} orders", orders.size());
    }

    private void initializeReviews() {
        List<User> allUsers = userRepo.findAll();
        List<Product> allProducts = productRepository.findAll();
        if (allUsers.isEmpty() || allProducts.isEmpty()) {
            log.warn("Skipping reviews initialization: users or products not found");
            return;
        }

        Random random = new Random(42);
        String[] comments = {
            "Excellent product! Highly recommended.", "Good quality for the price.",
            "Fast delivery and great packaging.", "Not bad, but could be better.",
            "Amazing! Exceeded my expectations.", "Perfect gift for my family.",
            "Very satisfied with this purchase.", "Decent product, worth buying.",
            "Outstanding quality and design.", "Will definitely buy again!",
            "Great value for money.", "The best product I've ever bought.",
            "Comfortable and durable.", "Looks exactly like the pictures.",
            "Easy to use and very effective.", "Impressive build quality.",
            "My kids love it!", "Stylish and functional.",
            "Arrived on time and in perfect condition.", "Five stars all the way!",
            "Better than expected.", "Solid construction.",
            "Beautiful design and great performance.", "Highly recommend to everyone.",
            "Perfect size and color.", "Very happy with this purchase.",
            "Good customer service too.", "Will order more colors.",
            "Fantastic product at a great price.", "Exactly what I was looking for.",
            "Top quality materials.", "Works perfectly as described.",
            "Love the attention to detail.", "Best purchase this year!"
        };

        List<Review> reviews = new ArrayList<>();
        for (int i = 0; i < 35; i++) {
            User user = allUsers.get((i % (allUsers.size() - 1)) + 1);
            Product product = allProducts.get(i % allProducts.size());

            Review review = Review.builder()
                .rating(3 + random.nextInt(3)) // 3-5 stars
                .comment(comments[i % comments.length])
                .product(product)
                .user(user)
                .createdAt(LocalDateTime.now().minusDays(30 - i))
                .build();

            reviews.add(review);
        }

        reviewRepository.saveAll(reviews);
        log.info("Initialized {} reviews", reviews.size());
    }

    private void initializeWishlist() {
        List<User> allUsers = userRepo.findAll();
        List<Product> allProducts = productRepository.findAll();
        if (allUsers.isEmpty() || allProducts.isEmpty()) {
            log.warn("Skipping wishlist initialization: users or products not found");
            return;
        }

        Random random = new Random(42);
        List<WishlistItem> wishlistItems = new ArrayList<>();
        Set<String> seen = new HashSet<>(); // Track unique user-product pairs

        // Each user (except admin) gets 2-4 wishlist items
        for (int i = 1; i < allUsers.size(); i++) {
            User user = allUsers.get(i);
            int itemCount = 2 + random.nextInt(3);

            for (int j = 0; j < itemCount; j++) {
                Product product = allProducts.get(random.nextInt(allProducts.size()));
                String key = user.getId() + "-" + product.getId();
                if (seen.contains(key)) continue;
                seen.add(key);

                WishlistItem item = WishlistItem.builder()
                    .user(user)
                    .product(product)
                    .addedAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                    .build();

                wishlistItems.add(item);
            }
        }

        // Ensure we have at least 35 items
        int attempts = 0;
        while (wishlistItems.size() < 40 && attempts < 500) {
            attempts++;
            User user = allUsers.get(1 + random.nextInt(allUsers.size() - 1));
            Product product = allProducts.get(random.nextInt(allProducts.size()));
            String key = user.getId() + "-" + product.getId();
            if (seen.contains(key)) continue;
            seen.add(key);

            WishlistItem item = WishlistItem.builder()
                .user(user)
                .product(product)
                .addedAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                .build();

            wishlistItems.add(item);
        }

        wishlistRepository.saveAll(wishlistItems);
        log.info("Initialized {} wishlist items", wishlistItems.size());
    }
}
