package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return DeveloperResponseDTO.from(findOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(DeveloperSummaryResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request) {
        assertUnique(request.getEmail(), request.getPhoneNumber(),
                request.getGitHubUrl(), request.getLinkedInUrl(), null);

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGitHubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setCity(request.getCity());
        developer.setSkills(skillResolver.resolve(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findOrThrow(developerId);
        assertUnique(request.email(), request.phoneNumber(),
                request.gitHubUrl(), request.linkedInUrl(), developerId);

        // PUT = full replacement: optional fields that are absent are cleared.
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setGithubInURL(request.gitHubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setCity(request.city());
        developer.setSkills(skillResolver.resolve(request.skills()));

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findOrThrow(developerId);
        assertUnique(request.email(), request.phoneNumber(),
                request.gitHubUrl(), request.linkedInUrl(), developerId);

        // PATCH: null (omitted or explicit) = leave unchanged.
        if (request.name() != null) developer.setName(request.name());
        if (request.email() != null) developer.setEmail(request.email());
        if (request.phoneNumber() != null) developer.setPhoneNumber(request.phoneNumber());
        if (request.bio() != null) developer.setBio(request.bio());
        if (request.yearsOfExperience() != null) developer.setYearsOfExperience(request.yearsOfExperience());
        if (request.gitHubUrl() != null) developer.setGithubInURL(request.gitHubUrl());
        if (request.linkedInUrl() != null) developer.setLinkedInURL(request.linkedInUrl());
        if (request.city() != null) developer.setCity(request.city());
        if (request.skills() != null) developer.setSkills(skillResolver.resolve(request.skills()));

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    // ─── helpers ─────────────────────────────────────────────────

    private Developer findOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + developerId));
    }

    /** Rejects values already used by a DIFFERENT developer (selfId is the developer being updated, or null). */
    private void assertUnique(String email, String phone, String github, String linkedIn, Long selfId) {
        checkUnique(email, developerRepository::findByEmail, selfId, "email");
        checkUnique(phone, developerRepository::findByPhoneNumber, selfId, "phone number");
        checkUnique(github, developerRepository::findByGithubInURL, selfId, "GitHub username");
        checkUnique(linkedIn, developerRepository::findByLinkedInURL, selfId, "LinkedIn URL");
    }

    private void checkUnique(String value,
                             java.util.function.Function<String, Optional<Developer>> finder,
                             Long selfId, String label) {
        if (value == null) {
            return;
        }
        finder.apply(value)
                .filter(existing -> !existing.getDeveloperId().equals(selfId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("A developer with this " + label + " already exists");
                });
    }
}
