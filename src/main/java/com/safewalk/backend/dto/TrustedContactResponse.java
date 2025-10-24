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
@Schema(description = "Trusted contact information")
public class TrustedContactResponse {

    @Schema(description = "Contact ID", example = "1")
    private Long id;

    @Schema(description = "Contact's name", example = "Maria Bianchi")
    private String name;

    @Schema(description = "Contact's phone number", example = "+393451234567")
    private String phoneNumber;

    @Schema(description = "Call priority", example = "1")
    private Integer priority;

    @Schema(description = "Contact's email", example = "maria.bianchi@email.com")
    private String email;

    @Schema(description = "Relationship", example = "sister")
    private String relationship;
}
