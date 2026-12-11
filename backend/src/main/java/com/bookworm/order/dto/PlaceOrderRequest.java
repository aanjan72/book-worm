package com.bookworm.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class PlaceOrderRequest {
    @NotNull private UUID cartId;
    private UUID addressId;    // use saved address
    private String notes;
}
