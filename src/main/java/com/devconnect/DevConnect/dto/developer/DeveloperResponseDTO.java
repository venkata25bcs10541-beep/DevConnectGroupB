package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response contract for a single developer (GET by id, POST, PUT, PATCH).
 * IDs and timestamps are server-controlled and only ever appear in responses.
 * Skills are flattened to names; owned projects are NOT embedded
 * (use GET /api/v1/projects/developer/{id}).
 */
public record DeveloperResponseDTO(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        Double yearsOfExperience,
        String githubUrl,
        String linkedinUrl,
        List<String> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static DeveloperResponseDTO from(Developer developer) {
        List<String> skillNames = developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream().map(s -> s.getName()).sorted().toList();

        return new DeveloperResponseDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getYearsOfExperience(),
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                skillNames,
                developer.getCreatedAt(),
                developer.getUpdatedAt());
    }
}
