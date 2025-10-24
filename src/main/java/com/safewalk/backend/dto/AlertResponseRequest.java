package com.safewalk.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User response to an alert")
public class AlertResponseRequest {

    @NotNull(message = "Response is required")
    @Schema(description = "Whether everything is OK", example = "true", required = true)
    private Boolean isOk;

    @Schema(description = "Optional message from user", example = "Just stopped for coffee")
    private String message;
}
