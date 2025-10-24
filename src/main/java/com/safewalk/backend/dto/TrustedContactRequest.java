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
@Schema(description = "Request to add/update a trusted contact")
public class TrustedContactRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    @Schema(description = "Contact's name", example = "Maria Bianchi", required = true)
    private String name;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    @Schema(description = "Contact's phone number", example = "+393451234567", required = true)
    private String phoneNumber;

    @NotNull(message = "Priority is required")
    @Min(value = 1, message = "Priority must be at least 1")
    @Max(value = 10, message = "Priority must be at most 10")
    @Schema(description = "Call priority (1 = first, 2 = second, etc.)", example = "1", required = true)
    private Integer priority;

    @Email(message = "Invalid email format")
    @Schema(description = "Contact's email (optional)", example = "maria.bianchi@email.com")
    private String email;

    @Schema(description = "Relationship to user", example = "sister")
    private String relationship;
}
