package com.safewalk.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "GPS location update from device")
public class LocationUpdateRequest {

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    @Schema(description = "Current latitude", example = "45.4642", required = true)
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    @Schema(description = "Current longitude", example = "9.1900", required = true)
    private Double longitude;

    @Schema(description = "GPS accuracy in meters", example = "10.5")
    private Double accuracy;

    @Schema(description = "Timestamp of location reading", example = "2025-10-12T14:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "Current speed in km/h", example = "45.5")
    private Double speed;
}
