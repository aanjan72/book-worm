package com.bookworm.catalog.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data @Builder
public class BookCardResponse {
    private UUID id;
    private String title;
    private String coverImageUrl;
    private List<AuthorResponse> authors;
    private List<CategoryResponse> categories;
    private List<BookFormatResponse> formats;
    private BigDecimal averageRating;
    private int totalReviews;
    private LocalDate estimatedDelivery;
}
