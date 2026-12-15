package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{id} (FULL replacement).
 * title, description and status are required. "skills" omitted/null clears the skill set.
 * The owner is not part of this contract: ownership cannot be changed through PUT.
 */
public record UpdateProjectRequestDTO(
        @NotBlank(message = "Title is required and must not be blank")
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        String title,

        @NotBlank(message = "Description is required and must not be blank")
        @Size(max = 4000, message = "Description must not exceed 4000 characters")
        String description,

        @NotNull(message = "Status is required")
        ProjectStatus status,

        List<@NotBlank @Size(max = 100) String> skills) {
}
