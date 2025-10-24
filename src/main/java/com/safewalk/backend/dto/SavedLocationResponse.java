package com.safewalk.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Saved location information")
public class SavedLocationResponse {

    @Schema(description = "Location ID", example = "1")
    private Long id;

    @Schema(description = "Location name", example = "Home")
    private String name;

    @Schema(description = "Latitude", example = "45.4642")
    private Double latitude;

    @Schema(description = "Longitude", example = "9.1900")
    private Double longitude;

    @Schema(description = "Safe radius in meters", example = "100")
    private Integer radiusMeters;

    @Schema(description = "Address", example = "Via Roma 10, Milano")
    private String address;
}
