package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id} (PARTIAL update).
 *
 * Semantics:
 *  - A field that is omitted stays unchanged.
 *  - An explicit JSON null is treated exactly like an omitted field (unchanged);
 *    PATCH therefore cannot clear a field. Use PUT to clear optional fields.
 *  - A supplied non-null value is validated with the same rules as create/PUT.
 *  - A supplied "skills" list REPLACES the skill set; an empty list removes all skills.
 */
public record PatchDeveloperRequestDTO(
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
        String name,

        @Email(message = "Email must be a valid email address")
        String email,

        @Pattern(regexp = "^\\+?[0-9]{10,15}$",
                message = "Phone number must be 10-15 digits, optionally starting with +")
        String phoneNumber,

        @Size(max = 2000, message = "Bio must not exceed 2000 characters")
        @Pattern(regexp = ".*\\S.*", message = "Bio must not be blank")
        String bio,

        @Min(value = 0, message = "Years of experience cannot be negative")
        @Max(value = 60, message = "Years of experience cannot exceed 60")
        Double yearsOfExperience,

        @Pattern(regexp = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$",
                message = "GitHub username must be 1-39 characters, alphanumeric or hyphens, "
                        + "and cannot begin or end with a hyphen")
        String gitHubUrl,

        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        String linkedInUrl,

        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        List<@NotBlank @Size(max = 100) String> skills) {
}
