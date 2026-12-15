package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;

import java.util.List;

public interface DeveloperService {

    List<DeveloperSummaryResponseDTO> getAllDevelopers();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the id is unknown */
    DeveloperResponseDTO getDeveloperByID(Long developerId);

    List<DeveloperSummaryResponseDTO> getDevelopersBySkill(String skill);

    /** @throws com.devconnect.DevConnect.exception.DuplicateResourceException on duplicate email/phone/github/linkedin */
    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);

    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);
}
