package com.bookworm.recommendation.controller;

import com.bookworm.catalog.dto.BookCardResponse;
import com.bookworm.recommendation.service.RecommendationService;
import com.bookworm.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "Personalised book recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get personalised recommendations for the current user")
    public ResponseEntity<List<BookCardResponse>> getRecommendations(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(recommendationService.forUser(principal.getId()));
    }

    @GetMapping("/popular")
    @Operation(summary = "Get popular books (public)")
    public ResponseEntity<List<BookCardResponse>> getPopular() {
        return ResponseEntity.ok(recommendationService.popular());
    }
}
