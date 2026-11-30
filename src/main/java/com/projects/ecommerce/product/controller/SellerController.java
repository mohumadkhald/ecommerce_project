package com.projects.ecommerce.product.controller;

import com.projects.ecommerce.product.dto.ProductDto;
import com.projects.ecommerce.product.service.ProductQueryService;
import com.projects.ecommerce.user.dto.UserDto;
import com.projects.ecommerce.user.model.Role;
import com.projects.ecommerce.user.repository.UserRepo;
import com.projects.ecommerce.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sellers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Sellers", description = "Seller management APIs for frontend")
public class SellerController {

    private final ProductQueryService productQueryService;
    private final UserRepo userRepo;

    @GetMapping
    @Operation(summary = "Get all sellers", description = "Returns a list of all sellers")
    public ResponseEntity<List<Map<String, Object>>> getAllSellers() {
        List<UserDto> sellers = userRepo.findAllByRole(Role.SELLER).stream()
                .map(user -> {
                    UserDto dto = UserDto.builder()
                            .userId(user.getId())
                            .firstName(user.getFirstname())
                            .lastName(user.getLastname())
                            .email(user.getEmail())
                            .phone(user.getPhone())
                            .imageUrl(user.getImgUrl())
                            .role(user.getRole().toString())
                            .build();
                    return dto;
                })
                .collect(Collectors.toList());

        List<Map<String, Object>> result = sellers.stream()
                .map(seller -> {
                    List<ProductDto> products = productQueryService.findAllByCreatedBy(seller.getEmail());
                    Map<String, Object> sellerInfo = Map.<String, Object>of(
                            "id", seller.getUserId(),
                            "name", seller.getFirstName() + " " + seller.getLastName(),
                            "email", seller.getEmail(),
                            "phone", seller.getPhone(),
                            "imageUrl", seller.getImageUrl(),
                            "productCount", products.size(),
                            "products", products
                    );
                    return sellerInfo;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{email}/products")
    @Operation(summary = "Get seller's products", description = "Returns all products by a specific seller")
    public ResponseEntity<List<ProductDto>> getSellerProducts(
            @PathVariable String email) {
        List<ProductDto> products = productQueryService.findAllByCreatedBy(email);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/emails")
    @Operation(summary = "Get all seller emails", description = "Returns a list of all seller emails for a subcategory")
    public ResponseEntity<List<String>> getSellerEmails(
            @RequestParam(required = false, defaultValue = "0") Integer subId) {
        List<String> emails = productQueryService.getAllEmailSellers(subId);
        return ResponseEntity.ok(emails);
    }

    @GetMapping("/{email}/info")
    @Operation(summary = "Get seller info", description = "Returns seller information with product count")
    public ResponseEntity<Map<String, Object>> getSellerInfo(
            @PathVariable String email) {
        List<ProductDto> products = productQueryService.findAllByCreatedBy(email);

        var user = userRepo.findByEmail(email);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> info = Map.<String, Object>of(
                "id", user.getId(),
                "name", user.getFirstname() + " " + user.getLastname(),
                "email", user.getEmail(),
                "phone", user.getPhone(),
                "imageUrl", user.getImgUrl(),
                "productCount", products.size(),
                "role", user.getRole().toString()
        );
        return ResponseEntity.ok(info);
    }
}
