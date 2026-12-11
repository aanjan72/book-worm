package com.bookworm.catalog.dto;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data @Builder
public class AuthorResponse {
    private UUID id;
    private String name;
    private String biography;
    private String photoUrl;
}
