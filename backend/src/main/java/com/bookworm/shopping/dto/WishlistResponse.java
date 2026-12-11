package com.bookworm.shopping.dto;

import lombok.Builder;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data @Builder
public class WishlistResponse {
    private UUID id;
    private String name;
    private List<WishlistItemResponse> items;
}
