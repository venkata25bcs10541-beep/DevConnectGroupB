package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} (PARTIAL update).
 *
 *  - Omitted field  -> unchanged.
 *  - Explicit null  -> treated the same as omitted (unchanged); PATCH cannot clear a field.
 *  - Supplied "skills" list REPLACES the skill set (empty list removes all skills).
 */
public record PatchProjectRequestDTO(
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
        String title,

        @Size(max = 4000, message = "Description must not exceed 4000 characters")
        @Pattern(regexp = ".*\\S.*", message = "Description must not be blank")
        String description,

        ProjectStatus status,

        List<@jakarta.validation.constraints.NotBlank @Size(max = 100) String> skills) {
}
