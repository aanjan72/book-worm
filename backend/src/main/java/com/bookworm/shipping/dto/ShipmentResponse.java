package com.bookworm.shipping.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data @Builder
public class ShipmentResponse {
    private UUID id;
    private UUID orderId;
    private String trackingNumber;
    private String carrier;
    private String status;
    private LocalDate estimatedDelivery;
    private LocalDate actualDelivery;
    private List<ShipmentEventResponse> events;
}
