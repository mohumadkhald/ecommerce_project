package com.projects.ecommerce.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponValidationDto {
    private boolean isValid;
    private String message;
    private BigDecimal discountAmount;
    private BigDecimal finalTotal;
}
