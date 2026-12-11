package com.bookworm.catalog.service;

import com.bookworm.catalog.dto.*;
import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.catalog.entity.Category;
import com.bookworm.catalog.entity.Author;
import com.bookworm.catalog.repository.AuthorRepository;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.catalog.repository.CategoryRepository;
import com.bookworm.catalog.repository.PublisherRepository;
import com.bookworm.common.dto.PageableResponse;
import com.bookworm.exception.BookNotFoundException;
import com.bookworm.review.dto.ReviewResponse;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;

    /**
     * Lists books with optional filters: categorySlug, authorId, publisherId,
     * format, minPrice, maxPrice, q (full-text search on title/author name).
     */
    @Transactional(readOnly = true)
    public PageableResponse<BookCardResponse> listBooks(Map<String, String> params, Pageable pageable) {
        String q = params.get("q");

        // If a free-text query is supplied delegate to the dedicated search query.
        if (q != null && !q.isBlank()) {
            Page<Book> page = bookRepository.search(q.trim(), pageable);
            return PageableResponse.from(page.map(this::toCard));
        }

        // Otherwise build a Specification from the remaining filters.
        Specification<Book> spec = buildSpecification(params);
        Page<Book> page = bookRepository.findAll(spec, pageable);
        return PageableResponse.from(page.map(this::toCard));
    }

    /**
     * Returns a single book's full detail view, including an empty review list
     * (reviews will be populated by a dedicated review service when available).
     */
    @Transactional(readOnly = true)
    public BookDetailResponse getBook(UUID id) {
        Book book = bookRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BookNotFoundException(id.toString()));

        PublisherResponse publisherResponse = book.getPublisher() != null
                ? PublisherResponse.builder()
                        .id(book.getPublisher().getId())
                        .name(book.getPublisher().getName())
                        .description(book.getPublisher().getDescription())
                        .website(book.getPublisher().getWebsite())
                        .build()
                : null;

        List<AuthorResponse> authors = book.getAuthors().stream()
                .map(a -> AuthorResponse.builder()
                        .id(a.getId())
                        .name(a.getName())
                        .biography(a.getBiography())
                        .photoUrl(a.getPhotoUrl())
                        .build())
                .collect(Collectors.toList());

        List<CategoryResponse> categories = book.getCategories().stream()
                .map(c -> CategoryResponse.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .slug(c.getSlug())
                        .description(c.getDescription())
                        .build())
                .collect(Collectors.toList());

        List<BookFormatResponse> formats = book.getFormats().stream()
                .map(f -> BookFormatResponse.builder()
                        .id(f.getId())
                        .formatType(f.getFormatType())
                        .price(f.getPrice())
                        .available(f.isAvailable())
                        .build())
                .collect(Collectors.toList());

        // Reviews are managed by the review module; return empty list as placeholder.
        List<ReviewResponse> reviews = Collections.emptyList();

        return BookDetailResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .subtitle(book.getSubtitle())
                .description(book.getDescription())
                .language(book.getLanguage())
                .isbn(book.getIsbn())
                .pageCount(book.getPageCount())
                .publishedDate(book.getPublishedDate())
                .coverImageUrl(book.getCoverImageUrl())
                .averageRating(book.getAverageRating())
                .totalReviews(book.getTotalReviews())
                .publisher(publisherResponse)
                .authors(authors)
                .categories(categories)
                .formats(formats)
                .reviews(reviews)
                .estimatedDelivery(LocalDate.now().plusDays(5))
                .build();
    }

    @Transactional(readOnly = true)
    public PageableResponse<BookCardResponse> getBestsellers(Pageable pageable) {
        Page<Book> page = bookRepository.findBestsellers(pageable);
        return PageableResponse.from(page.map(this::toCard));
    }

    @Transactional(readOnly = true)
    public PageableResponse<BookCardResponse> getNewReleases(Pageable pageable) {
        Page<Book> page = bookRepository.findNewReleases(pageable);
        return PageableResponse.from(page.map(this::toCard));
    }

    @Transactional(readOnly = true)
    public List<BookCardResponse> getRelated(UUID bookId, int limit) {
        // Verify the source book exists first.
        bookRepository.findByIdAndDeletedAtIsNull(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId.toString()));

        Page<Book> page = bookRepository.findRelated(bookId, PageRequest.of(0, limit));
        return page.getContent().stream()
                .map(this::toCard)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private BookCardResponse toCard(Book book) {
        List<AuthorResponse> authors = book.getAuthors().stream()
                .map(a -> AuthorResponse.builder()
                        .id(a.getId())
                        .name(a.getName())
                        .build())
                .collect(Collectors.toList());

        List<CategoryResponse> categories = book.getCategories().stream()
                .map(c -> CategoryResponse.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .slug(c.getSlug())
                        .build())
                .collect(Collectors.toList());

        List<BookFormatResponse> formats = book.getFormats().stream()
                .map(f -> BookFormatResponse.builder()
                        .id(f.getId())
                        .formatType(f.getFormatType())
                        .price(f.getPrice())
                        .available(f.isAvailable())
                        .build())
                .collect(Collectors.toList());

        return BookCardResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .coverImageUrl(book.getCoverImageUrl())
                .authors(authors)
                .categories(categories)
                .formats(formats)
                .averageRating(book.getAverageRating())
                .totalReviews(book.getTotalReviews())
                .estimatedDelivery(LocalDate.now().plusDays(5))
                .build();
    }

    /**
     * Builds a JPA Specification from the supported query parameters.
     * Supported params: categorySlug, authorId, publisherId, format,
     *                   minPrice, maxPrice.
     */
    private Specification<Book> buildSpecification(Map<String, String> params) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Only non-deleted, available books.
            predicates.add(cb.isNull(root.get("deletedAt")));
            predicates.add(cb.isTrue(root.get("available")));

            String categorySlug = params.get("categorySlug");
            if (categorySlug != null && !categorySlug.isBlank()) {
                Join<Object, Object> categories = root.join("categories", JoinType.INNER);
                predicates.add(cb.equal(categories.get("slug"), categorySlug.trim()));
            }

            String authorId = params.get("authorId");
            if (authorId != null && !authorId.isBlank()) {
                try {
                    UUID authorUuid = UUID.fromString(authorId.trim());
                    Join<Object, Object> authors = root.join("authors", JoinType.INNER);
                    predicates.add(cb.equal(authors.get("id"), authorUuid));
                } catch (IllegalArgumentException ignored) {
                    // Invalid UUID – skip the filter rather than throw.
                }
            }

            String publisherId = params.get("publisherId");
            if (publisherId != null && !publisherId.isBlank()) {
                try {
                    UUID publisherUuid = UUID.fromString(publisherId.trim());
                    predicates.add(cb.equal(root.get("publisher").get("id"), publisherUuid));
                } catch (IllegalArgumentException ignored) {
                    // Invalid UUID – skip the filter.
                }
            }

            String format = params.get("format");
            String minPrice = params.get("minPrice");
            String maxPrice = params.get("maxPrice");

            if (format != null && !format.isBlank()
                    || minPrice != null && !minPrice.isBlank()
                    || maxPrice != null && !maxPrice.isBlank()) {

                Join<Object, Object> formats = root.join("formats", JoinType.INNER);
                predicates.add(cb.isTrue(formats.get("available")));

                if (format != null && !format.isBlank()) {
                    predicates.add(cb.equal(
                            cb.lower(formats.get("formatType")),
                            format.trim().toLowerCase()));
                }

                if (minPrice != null && !minPrice.isBlank()) {
                    try {
                        BigDecimal min = new BigDecimal(minPrice.trim());
                        predicates.add(cb.greaterThanOrEqualTo(formats.get("price"), min));
                    } catch (NumberFormatException ignored) {}
                }

                if (maxPrice != null && !maxPrice.isBlank()) {
                    try {
                        BigDecimal max = new BigDecimal(maxPrice.trim());
                        predicates.add(cb.lessThanOrEqualTo(formats.get("price"), max));
                    } catch (NumberFormatException ignored) {}
                }
            }

            // Avoid duplicate rows when multiple joins are involved.
            if (query != null) {
                query.distinct(true);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
