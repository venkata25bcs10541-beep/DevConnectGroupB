package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;

/** Response for a single project. The owner is a bounded summary (id + name), not an entity graph. */
public record ProjectResponseDTO(
        Long id,
        String title,
        String description,
        ProjectStatus status,
        Long ownerId,
        String ownerName,
        List<String> skills,
        int memberCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static ProjectResponseDTO from(Project project) {
        return new ProjectResponseDTO(
                project.getProjectId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                project.getOwner().getDeveloperId(),
                project.getOwner().getName(),
                project.getSkills().stream().map(s -> s.getName()).sorted().toList(),
                project.getMembers() == null ? 0 : project.getMembers().size(),
                project.getCreatedAt(),
                project.getUpdatedAt());
    }
}
