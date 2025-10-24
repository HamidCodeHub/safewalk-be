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
@Schema(description = "Generic success response")
public class SuccessResponse {

    @Schema(description = "Success message", example = "Trip completed successfully")
    private String message;

    @Schema(description = "Additional data")
    private Object data;
}
