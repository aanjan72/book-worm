package com.bookworm.review.dto;

import lombok.Builder;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder
public class ReviewResponse {
    private UUID id;
    private UUID bookId;
    private UUID userId;
    private String reviewerName;
    private short rating;
    private String title;
    private String body;
    private OffsetDateTime createdAt;
}
