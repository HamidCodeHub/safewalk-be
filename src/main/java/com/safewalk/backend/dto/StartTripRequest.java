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
@Schema(description = "Request to start a safety trip")
public class StartTripRequest {

    @NotNull(message = "Destination ID is required")
    @Schema(description = "ID of the saved destination", example = "1", required = true)
    private Long destinationId;

    @Schema(description = "Current latitude (if not provided, will be fetched from device)", example = "45.4642")
    private Double currentLatitude;

    @Schema(description = "Current longitude (if not provided, will be fetched from device)", example = "9.1900")
    private Double currentLongitude;
}
