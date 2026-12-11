package com.bookworm.coupon.service;

import com.bookworm.coupon.entity.Coupon;
import com.bookworm.coupon.repository.CouponRepository;
import com.bookworm.exception.CouponException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    @Transactional(readOnly = true)
    public Coupon validate(String code, BigDecimal orderTotal) {
        Coupon coupon = couponRepository.findByCodeAndActiveTrue(code)
                .orElseThrow(() -> new CouponException("Invalid or inactive coupon code: " + code));

        if (coupon.getExpiresAt() != null && coupon.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new CouponException("Coupon has expired");
        }
        if (coupon.getMaxUsageCount() != null && coupon.getCurrentUsageCount() >= coupon.getMaxUsageCount()) {
            throw new CouponException("Coupon usage limit reached");
        }
        if (orderTotal.compareTo(coupon.getMinOrderValue()) < 0) {
            throw new CouponException(
                "Minimum order value of $" + coupon.getMinOrderValue() + " required for this coupon");
        }
        return coupon;
    }

    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        if ("PERCENTAGE".equals(coupon.getDiscountType())) {
            return subtotal.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        }
        return coupon.getDiscountValue().min(subtotal);
    }

    @Transactional
    public void incrementUsage(Coupon coupon) {
        coupon.setCurrentUsageCount(coupon.getCurrentUsageCount() + 1);
        couponRepository.save(coupon);
    }
}
