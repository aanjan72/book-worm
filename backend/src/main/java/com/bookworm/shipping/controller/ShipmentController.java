package com.bookworm.shipping.controller;

import com.bookworm.security.UserPrincipal;
import com.bookworm.shipping.dto.ShipmentResponse;
import com.bookworm.shipping.service.ShipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shipments")
@RequiredArgsConstructor
@Tag(name = "Shipments", description = "Track order shipments")
@SecurityRequirement(name = "bearerAuth")
public class ShipmentController {

    private final ShipmentService shipmentService;

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get shipment for an order")
    public ResponseEntity<ShipmentResponse> getByOrder(@AuthenticationPrincipal UserPrincipal principal,
                                                        @PathVariable UUID orderId) {
        return ResponseEntity.ok(shipmentService.getByOrderId(orderId));
    }

    @GetMapping("/{id}/tracking")
    @Operation(summary = "Get shipment tracking events")
    public ResponseEntity<ShipmentResponse> getTracking(@AuthenticationPrincipal UserPrincipal principal,
                                                         @PathVariable UUID id) {
        return ResponseEntity.ok(shipmentService.getTracking(id));
    }
}
