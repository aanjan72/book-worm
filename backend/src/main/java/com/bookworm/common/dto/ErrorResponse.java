package com.bookworm.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private String type;
    private String title;
    private int status;
    private String detail;
    private String instance;
    private OffsetDateTime timestamp;
    private Map<String, String> fieldErrors;

    public static ErrorResponse of(int status, String title, String detail, String instance) {
        return ErrorResponse.builder()
                .type("https://bookworm.com/errors/" + title.toLowerCase().replace(" ", "-"))
                .title(title)
                .status(status)
                .detail(detail)
                .instance(instance)
                .timestamp(OffsetDateTime.now())
                .build();
    }
}
