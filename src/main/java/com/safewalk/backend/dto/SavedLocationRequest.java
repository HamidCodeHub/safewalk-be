package com.safewalk.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to save a location")
public class SavedLocationRequest {

    @NotBlank(message = "Location name is required")
    @Size(min = 2, max = 50)
    @Schema(description = "Location name", example = "Home", required = true)
    private String name;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    @Schema(description = "Latitude coordinate", example = "45.4642", required = true)
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    @Schema(description = "Longitude coordinate", example = "9.1900", required = true)
    private Double longitude;

    @Min(value = 10, message = "Radius must be at least 10 meters")
    @Max(value = 1000, message = "Radius must be at most 1000 meters")
    @Schema(description = "Safe arrival radius in meters", example = "100")
    private Integer radiusMeters;

    @Schema(description = "Human-readable address", example = "Via Roma 10, Milano")
    private String address;
}
