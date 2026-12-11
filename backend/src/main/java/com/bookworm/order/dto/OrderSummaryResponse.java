package com.bookworm.order.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder
public class OrderSummaryResponse {
    private UUID id;
    private String orderNumber;
    private String status;
    private BigDecimal totalAmount;
    private int itemCount;
    private OffsetDateTime placedAt;
}
