package com.projects.ecommerce.product.controller;

import com.projects.ecommerce.product.dto.AllDetailsProductDto;
import com.projects.ecommerce.product.dto.ProductDto;
import com.projects.ecommerce.product.service.ProductQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Search", description = "Search APIs for products")
public class SearchController {

    private final ProductQueryService productQueryService;

    @GetMapping
    @Operation(summary = "Search products", description = "Search products by query with optional filters")
    public ResponseEntity<SearchResponse> search(
            @RequestParam String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subCategory,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) List<String> colors,
            @RequestParam(required = false) List<String> sizes,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int pageSize,
            @RequestParam(defaultValue = "createdOn") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, pageSize, sort);

        // Search by title
        Page<AllDetailsProductDto> products = productQueryService.findAll(
                pageable, minPrice, maxPrice, colors, sizes, available, null, subCategory, q);

        return ResponseEntity.ok(new SearchResponse(
                products.getContent(),
                products.getTotalElements(),
                products.getTotalPages(),
                products.getNumber(),
                products.getSize(),
                q
        ));
    }

    @GetMapping("/advanced")
    @Operation(summary = "Advanced search", description = "Advanced search with all filters")
    public ResponseEntity<Page<ProductDto>> advancedSearch(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subCategory,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) List<String> colors,
            @RequestParam(required = false) List<String> sizes,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int pageSize) {

        if (title != null && !title.isEmpty()) {
            return ResponseEntity.ok(productQueryService.getProductsByCategoryNameAndProdcutNameAndFilters(
                    category, title, colors, minPrice, maxPrice, sizes, available,
                    page, pageSize, Sort.by("createdOn").descending()));
        } else if (subCategory != null && !subCategory.isEmpty()) {
            return ResponseEntity.ok(productQueryService.getProductsByCategoryNameAndFilters(
                    subCategory, null, colors, minPrice, maxPrice, sizes, available,
                    page, pageSize, Sort.by("createdOn").descending()));
        } else {
            // Return all products with filters
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdOn").descending());
            var allProducts = productQueryService.findAll(
                    pageable, minPrice, maxPrice, colors, sizes, available, null, null, null);
            List<ProductDto> productDtos = allProducts.getContent().stream()
                    .map(p -> ProductDto.builder()
                            .productId(p.getProductId())
                            .productTitle(p.getProductTitle())
                            .imageUrls(p.getImageUrls())
                            .sku(p.getSku())
                            .price(p.getPrice())
                            .discountPercent(p.getDiscountPercent())
                            .discountPrice(p.getDiscountPrice())
                            .email(p.getEmail())
                            .subCategoryDto(p.getSubCategoryDto())
                            .build())
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(
                    new org.springframework.data.domain.PageImpl<>(
                            productDtos, pageable, allProducts.getTotalElements()));
        }
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get product suggestions", description = "Get product suggestions by subcategory")
    public ResponseEntity<List<ProductDto>> getSuggestions(
            @RequestParam(required = false, defaultValue = "0") Integer subId) {
        List<ProductDto> suggestions = productQueryService.getSuggestionProductsBySubCategory(subId);
        return ResponseEntity.ok(suggestions);
    }

    static class SearchResponse {
        private List<AllDetailsProductDto> results;
        private long totalResults;
        private int totalPages;
        private int currentPage;
        private int pageSize;
        private String query;

        SearchResponse(List<AllDetailsProductDto> results, long totalResults, int totalPages,
                       int currentPage, int pageSize, String query) {
            this.results = results;
            this.totalResults = totalResults;
            this.totalPages = totalPages;
            this.currentPage = currentPage;
            this.pageSize = pageSize;
            this.query = query;
        }

        public List<AllDetailsProductDto> getResults() { return results; }
        public long getTotalResults() { return totalResults; }
        public int getTotalPages() { return totalPages; }
        public int getCurrentPage() { return currentPage; }
        public int getPageSize() { return pageSize; }
        public String getQuery() { return query; }
    }
}
