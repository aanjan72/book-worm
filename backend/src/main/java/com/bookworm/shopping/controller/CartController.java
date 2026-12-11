package com.bookworm.shopping.controller;

import com.bookworm.security.UserPrincipal;
import com.bookworm.shopping.dto.*;
import com.bookworm.shopping.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping cart management")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get current cart")
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal UserPrincipal principal,
                                                 HttpServletRequest request) {
        return ResponseEntity.ok(cartService.getOrCreate(userId(principal), sessionId(request)));
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to cart")
    public ResponseEntity<CartResponse> addItem(@AuthenticationPrincipal UserPrincipal principal,
                                                 HttpServletRequest request,
                                                 @Valid @RequestBody AddToCartRequest body) {
        return ResponseEntity.ok(cartService.addItem(
                userId(principal), sessionId(request), body.getBookId(), body.getFormatId(), body.getQuantity()));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update cart item quantity")
    public ResponseEntity<CartResponse> updateItem(@AuthenticationPrincipal UserPrincipal principal,
                                                    HttpServletRequest request,
                                                    @PathVariable UUID itemId,
                                                    @Valid @RequestBody UpdateCartItemRequest body) {
        return ResponseEntity.ok(cartService.updateItem(userId(principal), sessionId(request), itemId, body.getQuantity()));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove item from cart")
    public ResponseEntity<CartResponse> removeItem(@AuthenticationPrincipal UserPrincipal principal,
                                                    HttpServletRequest request,
                                                    @PathVariable UUID itemId) {
        return ResponseEntity.ok(cartService.removeItem(userId(principal), sessionId(request), itemId));
    }

    @PostMapping("/coupon")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Apply coupon to cart")
    public ResponseEntity<CartResponse> applyCoupon(@AuthenticationPrincipal UserPrincipal principal,
                                                     HttpServletRequest request,
                                                     @Valid @RequestBody ApplyCouponRequest body) {
        return ResponseEntity.ok(cartService.applyCoupon(userId(principal), sessionId(request), body.getCode()));
    }

    @DeleteMapping("/coupon")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Remove coupon from cart")
    public ResponseEntity<CartResponse> removeCoupon(@AuthenticationPrincipal UserPrincipal principal,
                                                      HttpServletRequest request) {
        return ResponseEntity.ok(cartService.removeCoupon(userId(principal), sessionId(request)));
    }

    private UUID userId(UserPrincipal p) { return p != null ? p.getId() : null; }
    private String sessionId(HttpServletRequest r) { return r.getHeader("X-Session-Id"); }
}
