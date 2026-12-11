package com.bookworm.payment.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder
public class PaymentResponse {
    private UUID paymentId;
    private UUID orderId;
    private String status;
    private String transactionReference;
    private BigDecimal amount;
    private OffsetDateTime processedAt;
}
