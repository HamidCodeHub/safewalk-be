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
@Schema(description = "Alert information")
public class AlertResponse {

    @Schema(description = "Alert ID", example = "1")
    private Long id;

    @Schema(description = "Trip ID", example = "5")
    private Long tripId;

    @Schema(description = "Alert type", example = "STOPPED")
    private String type;

    @Schema(description = "Alert timestamp")
    private LocalDateTime timestamp;

    @Schema(description = "Whether user responded OK", example = "false")
    private Boolean userRespondedOk;

    @Schema(description = "User response time")
    private LocalDateTime userResponseTime;

    @Schema(description = "Whether trusted contact was called", example = "false")
    private Boolean contactCalled;

    @Schema(description = "Time when contact was called")
    private LocalDateTime contactCalledTime;

    @Schema(description = "Additional notes")
    private String notes;
}
