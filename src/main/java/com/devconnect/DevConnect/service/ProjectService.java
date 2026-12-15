package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;

import java.util.List;

public interface ProjectService {

    List<ProjectSummaryResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long projectId);

    List<ProjectSummaryResponseDTO> getProjectsBySkill(String skill);

    /** Projects owned by the given developer; 404 if the developer does not exist. */
    List<ProjectSummaryResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request);

    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request);
}
