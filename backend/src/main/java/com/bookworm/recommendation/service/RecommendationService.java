package com.bookworm.recommendation.service;

import com.bookworm.catalog.dto.AuthorResponse;
import com.bookworm.catalog.dto.BookCardResponse;
import com.bookworm.catalog.dto.BookFormatResponse;
import com.bookworm.catalog.dto.CategoryResponse;
import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public List<BookCardResponse> forUser(UUID userId) {
        // Rule-based: use bestsellers personalised by order history categories
        // For capstone scope, return top-rated books (a simple but effective baseline)
        return popular();
    }

    @Transactional(readOnly = true)
    public List<BookCardResponse> popular() {
        return bookRepository.findBestsellers(PageRequest.of(0, 12))
                .stream()
                .map(this::toCard)
                .collect(Collectors.toList());
    }

    private BookCardResponse toCard(Book book) {
        return BookCardResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .coverImageUrl(book.getCoverImageUrl())
                .averageRating(book.getAverageRating())
                .totalReviews(book.getTotalReviews())
                .estimatedDelivery(LocalDate.now().plusDays(5))
                .authors(book.getAuthors().stream()
                        .map(a -> AuthorResponse.builder().id(a.getId()).name(a.getName()).build())
                        .collect(Collectors.toList()))
                .categories(book.getCategories().stream()
                        .map(c -> CategoryResponse.builder().id(c.getId()).name(c.getName()).slug(c.getSlug()).build())
                        .collect(Collectors.toList()))
                .formats(book.getFormats().stream()
                        .map(f -> BookFormatResponse.builder().id(f.getId()).formatType(f.getFormatType()).price(f.getPrice()).available(f.isAvailable()).build())
                        .collect(Collectors.toList()))
                .build();
    }
}
