package com.bookworm.catalog.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder
public class BookFormatResponse {
    private UUID id;
    private String formatType;
    private BigDecimal price;
    private boolean available;
}
