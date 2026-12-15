package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Turns skill names from request DTOs into persisted Skill entities (find-or-create, case-insensitive). */
@Component
public class SkillResolver {

    private static final String DEFAULT_CATEGORY = "GENERAL";

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> names) {
        List<Skill> result = new ArrayList<>();
        if (names == null) {
            return result;
        }
        for (String raw : names) {
            String name = raw.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_CATEGORY)));
            if (!result.contains(skill)) {
                result.add(skill);
            }
        }
        return result;
    }
}
