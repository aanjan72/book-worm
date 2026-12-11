package com.bookworm.order.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder
public class OrderItemResponse {
    private UUID id;
    private UUID bookId;
    private UUID formatId;
    private String titleSnapshot;
    private String authorSnapshot;
    private String formatSnapshot;
    private BigDecimal price;
    private int quantity;
    private BigDecimal subtotal;
    private LocalDate estimatedDelivery;
}
