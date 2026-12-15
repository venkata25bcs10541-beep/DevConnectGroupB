package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    ProjectServiceImpl(ProjectRepository projectRepository,
                       DeveloperRepository developerRepository,
                       SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectSummaryResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectResponseDTO.from(findOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(ProjectSummaryResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id " + developerId);
        }
        return projectRepository.findByOwner_DeveloperId(developerId).stream()
                .map(ProjectSummaryResponseDTO::from).toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner (developer) not found with id " + request.ownerId()));
        assertTitleFree(owner.getDeveloperId(), request.title(), null);

        Project project = new Project();
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status() == null ? ProjectStatus.OPEN : request.status());
        project.setOwner(owner);
        project.setSkills(skillResolver.resolve(request.skills()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = findOrThrow(projectId);
        assertTitleFree(project.getOwner().getDeveloperId(), request.title(), projectId);

        // PUT = full replacement: absent skills clears them. Owner is immutable here.
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status());
        project.setSkills(skillResolver.resolve(request.skills()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = findOrThrow(projectId);
        if (request.title() != null) {
            assertTitleFree(project.getOwner().getDeveloperId(), request.title(), projectId);
            project.setTitle(request.title());
        }
        // PATCH: null (omitted or explicit) = leave unchanged.
        if (request.description() != null) project.setDescription(request.description());
        if (request.status() != null) project.setStatus(request.status());
        if (request.skills() != null) project.setSkills(skillResolver.resolve(request.skills()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    private Project findOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + projectId));
    }

    /** One owner cannot have two projects with the same title (case-insensitive). */
    private void assertTitleFree(Long ownerId, String title, Long selfId) {
        projectRepository.findByOwner_DeveloperIdAndTitleIgnoreCase(ownerId, title)
                .filter(existing -> !existing.getProjectId().equals(selfId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("This developer already has a project titled '" + title + "'");
                });
    }
}
