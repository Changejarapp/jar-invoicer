package com.changejar.invoicer.model.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
public class ErrorResponse {
    private int status;
    private String message;
    private Map<String, String> errors;

    @Builder.Default
    private Instant timestamp = Instant.now();
}
