package com.bookworm.order.controller;

import com.bookworm.common.dto.PageableResponse;
import com.bookworm.order.dto.*;
import com.bookworm.order.service.OrderService;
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
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Place and manage orders")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Place order from cart")
    public ResponseEntity<OrderPlacedResponse> placeOrder(@AuthenticationPrincipal UserPrincipal principal,
                                                           @Valid @RequestBody PlaceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(principal.getId(), request));
    }

    @GetMapping
    @Operation(summary = "List user's orders")
    public ResponseEntity<PageableResponse<OrderSummaryResponse>> listOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(orderService.listOrders(principal.getId(), pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details")
    public ResponseEntity<OrderDetailResponse> getOrder(@AuthenticationPrincipal UserPrincipal principal,
                                                         @PathVariable UUID id) {
        return ResponseEntity.ok(orderService.getOrder(id, principal.getId()));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel order (within 48 hours)")
    public ResponseEntity<Void> cancelOrder(@AuthenticationPrincipal UserPrincipal principal,
                                             @PathVariable UUID id) {
        orderService.cancelOrder(id, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
