package com.bookworm.shopping.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartResponse {
    private UUID id;
    private List<CartItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal shippingCharge;
    private BigDecimal discountAmount;
    private CartCouponResponse coupon;
    private BigDecimal total;
}
