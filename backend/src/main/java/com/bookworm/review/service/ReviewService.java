package com.bookworm.review.service;

import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.common.dto.PageableResponse;
import com.bookworm.exception.BookNotFoundException;
import com.bookworm.exception.DuplicateResourceException;
import com.bookworm.review.dto.ReviewRequest;
import com.bookworm.review.dto.ReviewResponse;
import com.bookworm.review.entity.Review;
import com.bookworm.review.repository.ReviewRepository;
import com.bookworm.user.entity.User;
import com.bookworm.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageableResponse<ReviewResponse> listReviews(UUID bookId, Pageable pageable) {
        return PageableResponse.from(
                reviewRepository.findByBookIdAndStatusAndDeletedAtIsNull(bookId, "PUBLISHED", pageable)
                        .map(this::toResponse));
    }

    @Transactional
    public ReviewResponse submitReview(UUID bookId, UUID userId, ReviewRequest request) {
        bookRepository.findByIdAndDeletedAtIsNull(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId.toString()));

        if (reviewRepository.existsByBookIdAndUserId(bookId, userId)) {
            throw new DuplicateResourceException("You have already reviewed this book");
        }

        User user = userRepository.findActiveById(userId).orElseThrow();

        Review review = Review.builder()
                .bookId(bookId)
                .userId(userId)
                .rating(request.getRating().shortValue())
                .title(request.getTitle())
                .body(request.getBody())
                .status("PUBLISHED")
                .build();

        Review saved = reviewRepository.save(review);
        recalculateRating(bookId);
        return toResponse(saved, user.getFirstName() + " " + user.getLastName().charAt(0) + ".");
    }

    private void recalculateRating(UUID bookId) {
        bookRepository.findByIdAndDeletedAtIsNull(bookId).ifPresent(book -> {
            double avg = reviewRepository.findAverageRating(bookId).orElse(0.0);
            int count = reviewRepository.countPublished(bookId);
            book.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
            book.setTotalReviews(count);
            bookRepository.save(book);
        });
    }

    private ReviewResponse toResponse(Review r) {
        return toResponse(r, "Reader");
    }

    private ReviewResponse toResponse(Review r, String reviewerName) {
        return ReviewResponse.builder()
                .id(r.getId())
                .bookId(r.getBookId())
                .userId(r.getUserId())
                .reviewerName(reviewerName)
                .rating(r.getRating())
                .title(r.getTitle())
                .body(r.getBody())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
