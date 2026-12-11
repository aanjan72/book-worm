package com.bookworm.shopping.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class CartCouponResponse {
    private String code;
    private BigDecimal discountAmount;
}
