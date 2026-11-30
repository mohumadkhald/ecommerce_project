package com.projects.ecommerce.coupon.controller;

import com.projects.ecommerce.coupon.dto.CouponDto;
import com.projects.ecommerce.coupon.dto.CouponRequestDto;
import com.projects.ecommerce.coupon.dto.CouponValidationDto;
import com.projects.ecommerce.coupon.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@AllArgsConstructor
@Tag(name = "Coupons", description = "Coupon management APIs")
public class CouponController {

    private final CouponService couponService;

    @PostMapping
    @Operation(summary = "Create a coupon", description = "Creates a new coupon (Admin only)")
    public ResponseEntity<CouponDto> createCoupon(@Valid @RequestBody CouponRequestDto requestDto) {
        CouponDto coupon = couponService.createCoupon(requestDto);
        return ResponseEntity.ok(coupon);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a coupon", description = "Updates an existing coupon (Admin only)")
    public ResponseEntity<CouponDto> updateCoupon(
            @PathVariable Integer id,
            @Valid @RequestBody CouponRequestDto requestDto) {
        CouponDto coupon = couponService.updateCoupon(id, requestDto);
        return ResponseEntity.ok(coupon);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a coupon", description = "Deletes a coupon (Admin only)")
    public ResponseEntity<Void> deleteCoupon(@PathVariable Integer id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get coupon by ID", description = "Retrieves a coupon by its ID")
    public ResponseEntity<CouponDto> getCoupon(@PathVariable Integer id) {
        CouponDto coupon = couponService.findById(id);
        return ResponseEntity.ok(coupon);
    }

    @GetMapping
    @Operation(summary = "Get all coupons", description = "Retrieves all coupons (Admin only)")
    public ResponseEntity<List<CouponDto>> getAllCoupons() {
        List<CouponDto> coupons = couponService.findAll();
        return ResponseEntity.ok(coupons);
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate a coupon", description = "Validates a coupon code for a given order total")
    public ResponseEntity<CouponValidationDto> validateCoupon(
            @RequestParam String code,
            @RequestParam BigDecimal orderTotal) {
        CouponValidationDto validation = couponService.validateCoupon(code, orderTotal);
        return ResponseEntity.ok(validation);
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle coupon status", description = "Toggles the active status of a coupon (Admin only)")
    public ResponseEntity<Void> toggleCouponStatus(@PathVariable Integer id) {
        couponService.toggleCouponStatus(id);
        return ResponseEntity.ok().build();
    }
}
