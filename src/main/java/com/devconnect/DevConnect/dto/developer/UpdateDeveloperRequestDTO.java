package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Request body for PUT /api/v1/developers/{id} (FULL replacement).
 *
 * Every required field must be supplied. Optional fields (githubUrl, linkedInUrl,
 * city, skills) that are omitted or null are CLEARED, because PUT replaces the
 * whole representation.
 */
public record UpdateDeveloperRequestDTO(
        @NotBlank(message = "Name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address")
        String email,

        @NotBlank(message = "Phone Number is required and must not be blank")
        @Pattern(regexp = "^\\+?[0-9]{10,15}$",
                message = "Phone number must be 10-15 digits, optionally starting with +")
        String phoneNumber,

        @NotBlank(message = "Bio is required and must not be blank")
        @Size(max = 2000, message = "Bio must not exceed 2000 characters")
        String bio,

        @NotNull(message = "Years of experience is required")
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
