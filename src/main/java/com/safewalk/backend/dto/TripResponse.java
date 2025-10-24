package com.safewalk.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Trip information")
public class TripResponse {

    @Schema(description = "Trip ID", example = "1")
    private Long id;

    @Schema(description = "User ID", example = "123")
    private Long userId;

    @Schema(description = "Destination name", example = "Home")
    private String destinationName;

    @Schema(description = "Starting latitude", example = "45.4642")
    private Double startLatitude;

    @Schema(description = "Starting longitude", example = "9.1900")
    private Double startLongitude;

    @Schema(description = "Destination latitude", example = "45.4700")
    private Double destinationLatitude;

    @Schema(description = "Destination longitude", example = "9.1950")
    private Double destinationLongitude;

    @Schema(description = "Estimated distance in kilometers", example = "5.2")
    private Double estimatedDistanceKm;

    @Schema(description = "Estimated time in minutes", example = "25")
    private Integer estimatedTimeMinutes;

    @Schema(description = "Trip status", example = "ACTIVE")
    private String status;

    @Schema(description = "Trip start time")
    private LocalDateTime startTime;

    @Schema(description = "Trip end time")
    private LocalDateTime endTime;

    @Schema(description = "Last location update time")
    private LocalDateTime lastLocationUpdateTime;

    @Schema(description = "Number of alerts triggered", example = "0")
    private Integer alertCount;
}
