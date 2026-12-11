package com.bookworm.review.controller;

import com.bookworm.common.dto.PageableResponse;
import com.bookworm.review.dto.ReviewRequest;
import com.bookworm.review.dto.ReviewResponse;
import com.bookworm.review.service.ReviewService;
import com.bookworm.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/books/{bookId}/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Book reviews and ratings")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    @Operation(summary = "List reviews for a book")
    public ResponseEntity<PageableResponse<ReviewResponse>> listReviews(
            @PathVariable UUID bookId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(reviewService.listReviews(bookId, pageable));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Submit a review")
    public ResponseEntity<ReviewResponse> submitReview(
            @PathVariable UUID bookId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.submitReview(bookId, principal.getId(), request));
    }
}
