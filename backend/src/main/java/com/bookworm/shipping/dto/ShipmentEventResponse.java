package com.bookworm.shipping.dto;

import lombok.Builder;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder
public class ShipmentEventResponse {
    private UUID id;
    private String status;
    private String description;
    private String location;
    private OffsetDateTime occurredAt;
}
