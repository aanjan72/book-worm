package com.bookworm.order.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class OrderAddressResponse {
    private String firstName, lastName;
    private String addressLine1, addressLine2;
    private String city, state, postalCode, country;
    private String phone, email;
}
