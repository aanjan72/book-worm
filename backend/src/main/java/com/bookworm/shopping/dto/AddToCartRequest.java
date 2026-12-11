package com.bookworm.shopping.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class AddToCartRequest {
    @NotNull private UUID bookId;
    @NotNull private UUID formatId;
    @Min(1) private int quantity = 1;
}
