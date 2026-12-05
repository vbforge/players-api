package com.vbforge.playersapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for renaming a club")
public record ClubTitleRequest(
        @Schema(description = "New club title (unique)", example = "Real Madrid")
        @NotBlank(message = "title should not be null or empty") String title) {
}
