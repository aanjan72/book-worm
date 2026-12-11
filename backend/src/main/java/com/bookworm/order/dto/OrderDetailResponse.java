package com.bookworm.order.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data @Builder
public class OrderDetailResponse {
    private UUID id;
    private String orderNumber;
    private String status;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal shippingCharge;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private OffsetDateTime placedAt;
    private OffsetDateTime cancelledAt;
    private List<OrderItemResponse> items;
    private OrderAddressResponse deliveryAddress;
}
