package com.bookworm.shopping.controller;

import com.bookworm.security.UserPrincipal;
import com.bookworm.shopping.dto.WishlistResponse;
import com.bookworm.shopping.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Save books for later")
@SecurityRequirement(name = "bearerAuth")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    @Operation(summary = "Get user's wishlist")
    public ResponseEntity<WishlistResponse> getWishlist(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(wishlistService.getOrCreate(principal.getId()));
    }

    @PostMapping("/items")
    @Operation(summary = "Add book to wishlist")
    public ResponseEntity<WishlistResponse> addItem(@AuthenticationPrincipal UserPrincipal principal,
                                                     @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(wishlistService.addItem(principal.getId(), UUID.fromString(body.get("bookId"))));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove item from wishlist")
    public ResponseEntity<Void> removeItem(@AuthenticationPrincipal UserPrincipal principal,
                                            @PathVariable UUID itemId) {
        wishlistService.removeItem(principal.getId(), itemId);
        return ResponseEntity.noContent().build();
    }
}
