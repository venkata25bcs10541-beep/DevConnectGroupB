package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/** Compact project representation for list / search / by-developer responses. */
public record ProjectSummaryResponseDTO(
        Long id,
        String title,
        ProjectStatus status,
        Long ownerId,
        List<String> skills) {

    public static ProjectSummaryResponseDTO from(Project project) {
        return new ProjectSummaryResponseDTO(
                project.getProjectId(),
                project.getTitle(),
                project.getStatus(),
                project.getOwner().getDeveloperId(),
                project.getSkills().stream().map(s -> s.getName()).sorted().toList());
    }
}
