package com.bookworm.user.controller;

import com.bookworm.security.UserPrincipal;
import com.bookworm.user.dto.AddressRequest;
import com.bookworm.user.dto.AddressResponse;
import com.bookworm.user.dto.UserResponse;
import com.bookworm.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile and address management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user's profile")
    public ResponseEntity<UserResponse> getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(userService.getProfile(principal.getId()));
    }

    @GetMapping("/me/addresses")
    @Operation(summary = "List all saved addresses")
    public ResponseEntity<List<AddressResponse>> getAddresses(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(userService.getAddresses(principal.getId()));
    }

    @PostMapping("/me/addresses")
    @Operation(summary = "Add a new address")
    public ResponseEntity<AddressResponse> addAddress(@AuthenticationPrincipal UserPrincipal principal,
                                                       @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.addAddress(principal.getId(), request));
    }

    @PutMapping("/me/addresses/{id}")
    @Operation(summary = "Update an address")
    public ResponseEntity<AddressResponse> updateAddress(@AuthenticationPrincipal UserPrincipal principal,
                                                          @PathVariable UUID id,
                                                          @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(userService.updateAddress(principal.getId(), id, request));
    }

    @DeleteMapping("/me/addresses/{id}")
    @Operation(summary = "Delete an address")
    public ResponseEntity<Void> deleteAddress(@AuthenticationPrincipal UserPrincipal principal,
                                               @PathVariable UUID id) {
        userService.deleteAddress(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
