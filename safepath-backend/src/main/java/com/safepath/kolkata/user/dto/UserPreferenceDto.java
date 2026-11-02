package com.safepath.kolkata.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User preference key-value pair")
public class UserPreferenceDto {

    @NotBlank(message = "Preference key is required")
    @Schema(description = "Preference key identifier", example = "dark_mode")
    private String key;

    @NotBlank(message = "Preference value is required")
    @Schema(description = "Preference value", example = "true")
    private String value;
}
