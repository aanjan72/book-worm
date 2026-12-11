package com.bookworm.order.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder
public class OrderPlacedResponse {
    private UUID orderId;
    private String orderNumber;
    private String status;
    private BigDecimal total;
    private OffsetDateTime placedAt;
}
