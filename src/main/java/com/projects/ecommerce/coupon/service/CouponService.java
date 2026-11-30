package com.projects.ecommerce.coupon.service;

import com.projects.ecommerce.coupon.dto.CouponDto;
import com.projects.ecommerce.coupon.dto.CouponRequestDto;
import com.projects.ecommerce.coupon.dto.CouponValidationDto;
import com.projects.ecommerce.coupon.model.Coupon;
import com.projects.ecommerce.coupon.repository.CouponRepository;
import com.projects.ecommerce.notification.model.Notification.NotificationType;
import com.projects.ecommerce.notification.service.NotificationService;
import com.projects.ecommerce.user.model.User;
import com.projects.ecommerce.user.repository.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final NotificationService notificationService;
    private final UserRepo userRepo;

    @Transactional
    public CouponDto createCoupon(CouponRequestDto requestDto) {
        if (couponRepository.existsByCode(requestDto.getCode())) {
            throw new RuntimeException("Coupon code already exists");
        }

        Coupon coupon = Coupon.builder()
                .code(requestDto.getCode().toUpperCase())
                .description(requestDto.getDescription())
                .discountType(requestDto.getDiscountType())
                .discountValue(requestDto.getDiscountValue())
                .minOrderAmount(requestDto.getMinOrderAmount())
                .maxDiscountAmount(requestDto.getMaxDiscountAmount())
                .usageLimit(requestDto.getUsageLimit())
                .usedCount(0)
                .startDate(requestDto.getStartDate())
                .endDate(requestDto.getEndDate())
                .isActive(true)
                .build();

        coupon = couponRepository.save(coupon);

        // Send notification to all users about the new coupon
        List<User> allUsers = userRepo.findAll();
        for (User user : allUsers) {
            notificationService.createNotification(
                    user.getId(),
                    "كوبون خصم جديد!",
                    "كوبون " + coupon.getCode() + " - خصم " + coupon.getDiscountValue() + 
                    (coupon.getDiscountType() == Coupon.DiscountType.PERCENTAGE ? "%" : " جنيه") +
                    (coupon.getDescription() != null ? " - " + coupon.getDescription() : ""),
                    NotificationType.NEW_COUPON
            );
        }

        return mapToDto(coupon);
    }

    @Transactional
    public CouponDto updateCoupon(Integer id, CouponRequestDto requestDto) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coupon not found"));

        if (!coupon.getCode().equals(requestDto.getCode().toUpperCase()) && 
            couponRepository.existsByCode(requestDto.getCode().toUpperCase())) {
            throw new RuntimeException("Coupon code already exists");
        }

        coupon.setCode(requestDto.getCode().toUpperCase());
        coupon.setDescription(requestDto.getDescription());
        coupon.setDiscountType(requestDto.getDiscountType());
        coupon.setDiscountValue(requestDto.getDiscountValue());
        coupon.setMinOrderAmount(requestDto.getMinOrderAmount());
        coupon.setMaxDiscountAmount(requestDto.getMaxDiscountAmount());
        coupon.setUsageLimit(requestDto.getUsageLimit());
        coupon.setStartDate(requestDto.getStartDate());
        coupon.setEndDate(requestDto.getEndDate());

        coupon = couponRepository.save(coupon);
        return mapToDto(coupon);
    }

    @Transactional
    public void deleteCoupon(Integer id) {
        if (!couponRepository.existsById(id)) {
            throw new RuntimeException("Coupon not found");
        }
        couponRepository.deleteById(id);
    }

    public CouponDto findById(Integer id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coupon not found"));
        return mapToDto(coupon);
    }

    public List<CouponDto> findAll() {
        return couponRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CouponValidationDto validateCoupon(String code, BigDecimal orderTotal) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElse(null);

        if (coupon == null) {
            return CouponValidationDto.builder()
                    .isValid(false)
                    .message("Coupon not found")
                    .build();
        }

        if (!coupon.getIsActive()) {
            return CouponValidationDto.builder()
                    .isValid(false)
                    .message("Coupon is not active")
                    .build();
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartDate())) {
            return CouponValidationDto.builder()
                    .isValid(false)
                    .message("Coupon has not started yet")
                    .build();
        }

        if (now.isAfter(coupon.getEndDate())) {
            return CouponValidationDto.builder()
                    .isValid(false)
                    .message("Coupon has expired")
                    .build();
        }

        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            return CouponValidationDto.builder()
                    .isValid(false)
                    .message("Coupon usage limit reached")
                    .build();
        }

        if (coupon.getMinOrderAmount() != null && orderTotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            return CouponValidationDto.builder()
                    .isValid(false)
                    .message("Minimum order amount is " + coupon.getMinOrderAmount())
                    .build();
        }

        BigDecimal discountAmount = calculateDiscount(coupon, orderTotal);
        BigDecimal finalTotal = orderTotal.subtract(discountAmount);

        return CouponValidationDto.builder()
                .isValid(true)
                .message("Coupon applied successfully")
                .discountAmount(discountAmount)
                .finalTotal(finalTotal)
                .build();
    }

    @Transactional
    public void incrementUsageCount(String code) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Coupon not found"));
        
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);
    }

    @Transactional
    public void toggleCouponStatus(Integer id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coupon not found"));
        
        coupon.setIsActive(!coupon.getIsActive());
        couponRepository.save(coupon);
    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal orderTotal) {
        BigDecimal discountAmount;

        if (coupon.getDiscountType() == Coupon.DiscountType.PERCENTAGE) {
            discountAmount = orderTotal.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            
            if (coupon.getMaxDiscountAmount() != null && 
                discountAmount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                discountAmount = coupon.getMaxDiscountAmount();
            }
        } else {
            discountAmount = coupon.getDiscountValue();
        }

        if (discountAmount.compareTo(orderTotal) > 0) {
            discountAmount = orderTotal;
        }

        return discountAmount;
    }

    private CouponDto mapToDto(Coupon coupon) {
        return CouponDto.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .description(coupon.getDescription())
                .discountType(coupon.getDiscountType())
                .discountValue(coupon.getDiscountValue())
                .minOrderAmount(coupon.getMinOrderAmount())
                .maxDiscountAmount(coupon.getMaxDiscountAmount())
                .usageLimit(coupon.getUsageLimit())
                .usedCount(coupon.getUsedCount())
                .startDate(coupon.getStartDate())
                .endDate(coupon.getEndDate())
                .isActive(coupon.getIsActive())
                .build();
    }
}
