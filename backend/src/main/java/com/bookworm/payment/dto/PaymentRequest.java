package com.bookworm.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class PaymentRequest {
    @NotNull private UUID orderId;
    @NotBlank private String method; // CREDIT_CARD, DEBIT_CARD, UPI, WALLET
    // Card details (optional for non-card methods)
    private CardDetails cardDetails;

    @Data
    public static class CardDetails {
        private String cardNumber;
        private String nameOnCard;
        private String expiryMonth;
        private String expiryYear;
        private String cvv;
    }
}
