package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /** Projects owned by a developer (traverses Project.owner -> Developer.developerId). */
    List<Project> findByOwner_DeveloperId(Long developerId);

    /** Used for the "same owner, same title" conflict rule. */
    Optional<Project> findByOwner_DeveloperIdAndTitleIgnoreCase(Long developerId, String title);

    /** Skill-based search over the project's skill set (case-insensitive). */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);
}
