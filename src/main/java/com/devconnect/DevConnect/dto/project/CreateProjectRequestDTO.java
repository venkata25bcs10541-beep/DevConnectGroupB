package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 * The owner is referenced by ID only. "status" is optional and defaults to OPEN.
 * Project ID and timestamps are server-controlled.
 */
public record CreateProjectRequestDTO(
        @NotBlank(message = "Title is required and must not be blank")
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        String title,

        @NotBlank(message = "Description is required and must not be blank")
        @Size(max = 4000, message = "Description must not exceed 4000 characters")
        String description,

        ProjectStatus status,

        @NotNull(message = "ownerId is required")
        Long ownerId,

        List<@NotBlank @Size(max = 100) String> skills) {
}
