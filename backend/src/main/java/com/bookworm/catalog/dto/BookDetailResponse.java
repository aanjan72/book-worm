package com.bookworm.catalog.dto;

import com.bookworm.review.dto.ReviewResponse;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data @Builder
public class BookDetailResponse {
    private UUID id;
    private String title;
    private String subtitle;
    private String description;
    private String language;
    private String isbn;
    private Integer pageCount;
    private LocalDate publishedDate;
    private String coverImageUrl;
    private BigDecimal averageRating;
    private int totalReviews;
    private PublisherResponse publisher;
    private List<AuthorResponse> authors;
    private List<CategoryResponse> categories;
    private List<BookFormatResponse> formats;
    private List<ReviewResponse> reviews;
    private LocalDate estimatedDelivery;
}
