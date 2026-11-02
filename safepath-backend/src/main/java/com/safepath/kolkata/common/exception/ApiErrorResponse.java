package com.safepath.kolkata.common.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API error response structure")
public class ApiErrorResponse {

    @Builder.Default
    @Schema(description = "Error timestamp in UTC", example = "2026-11-02T10:00:00Z")
    private Instant timestamp = Instant.now();

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Machine-readable error code", example = "VALIDATION_ERROR")
    private String code;

    @Schema(description = "Human-readable error summary", example = "Invalid request")
    private String message;

    @Builder.Default
    @Schema(description = "Detailed list of field or contextual errors")
    private List<String> details = new ArrayList<>();
}
