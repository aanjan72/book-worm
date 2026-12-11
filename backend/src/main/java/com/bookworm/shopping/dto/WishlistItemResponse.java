package com.bookworm.shopping.dto;

import lombok.Builder;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder
public class WishlistItemResponse {
    private UUID id;
    private UUID bookId;
    private OffsetDateTime addedAt;
}
