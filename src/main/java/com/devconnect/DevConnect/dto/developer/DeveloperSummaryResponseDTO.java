package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

import java.util.List;

/**
 * Bounded summary used for list / search responses: no bio, contact details
 * or timestamps, so list payloads stay small.
 */
public record DeveloperSummaryResponseDTO(
        Long id,
        String name,
        String email,
        Double yearsOfExperience,
        List<String> skills) {

    public static DeveloperSummaryResponseDTO from(Developer developer) {
        List<String> skillNames = developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream().map(s -> s.getName()).sorted().toList();
        return new DeveloperSummaryResponseDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getYearsOfExperience(),
                skillNames);
    }
}
