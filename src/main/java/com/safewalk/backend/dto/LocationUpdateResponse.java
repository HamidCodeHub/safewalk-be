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
@Schema(description = "Location update confirmation")
public class LocationUpdateResponse {

    @Schema(description = "Update ID", example = "1")
    private Long id;

    @Schema(description = "Distance remaining to destination in km", example = "2.3")
    private Double distanceRemainingKm;

    @Schema(description = "Estimated time remaining in minutes", example = "8")
    private Integer estimatedTimeRemainingMinutes;

    @Schema(description = "Whether user is on track", example = "true")
    private Boolean onTrack;

    @Schema(description = "Timestamp of update processing")
    private LocalDateTime timestamp;

    @Schema(description = "Any warning message", example = "You seem to be stopped. Everything OK?")
    private String warningMessage;
}
