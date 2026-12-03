package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Lecture 4: the in-memory ConcurrentHashMap is GONE.
 * All data now lives in PostgreSQL via DeveloperRepository.
 * The controller did not need to change — that's the power of layers.
 */
@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    // Constructor injection — Spring provides both repository beans
    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        // JOIN FETCH → 1 query instead of N+1
        return developerRepository.findAllWithSkills();
    }

    @Override
    public Developer getDeveloperByID(Long developerId) {
        // returns null if not found → controller sends 404
        return developerRepository.findWithSkillsById(developerId).orElse(null);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return getAllDevelopers();
        }
        return developerRepository.findBySkillName(skill);
    }

    @Override
    @Transactional
    public Developer addDeveloper(Developer newDeveloper) {
        // Business rule: email and phone number must be unique
        if (developerRepository.existsByEmailIgnoreCase(newDeveloper.getEmail())) {
            return null;   // controller sends 409 Conflict
        }
        if (newDeveloper.getPhoneNumber() != null &&
                developerRepository.existsByPhoneNumber(newDeveloper.getPhoneNumber())) {
            return null;
        }

        // Link skills to real Skill rows (create any that don't exist yet)
        newDeveloper.setSkills(resolveSkills(newDeveloper.getSkills()));

        // ID is null → Hibernate does INSERT; DB generates the ID; @PrePersist sets createdAt
        return developerRepository.save(newDeveloper);
    }

    @Override
    @Transactional
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null) {
            return null;   // controller sends 404
        }

        // PUT = full replace: copy every field (missing ones become null)
        existing.setName(newDeveloper.getName());
        existing.setEmail(newDeveloper.getEmail());
        existing.setPhoneNumber(newDeveloper.getPhoneNumber());
        existing.setBio(newDeveloper.getBio());
        existing.setCity(newDeveloper.getCity());
        existing.setLinkedInURL(newDeveloper.getLinkedInURL());
        existing.setGithubInURL(newDeveloper.getGithubInURL());
        existing.setYearsOfExperience(newDeveloper.getYearsOfExperience());
        existing.setSkills(resolveSkills(newDeveloper.getSkills()));

        // ID already set → Hibernate does UPDATE; @PreUpdate sets updatedAt
        return developerRepository.save(existing);
    }

    /**
     * Turns incoming skills into managed Skill entities:
     *  - {"id": 3}        → look up existing skill by ID
     *  - {"name": "Java"} → reuse existing "Java" or create it
     */
    private List<Skill> resolveSkills(List<Skill> incoming) {
        List<Skill> resolved = new ArrayList<>();
        if (incoming == null) {
            return resolved;
        }

        for (Skill s : incoming) {
            Skill skill = null;

            if (s.getId() != null) {
                skill = skillRepository.findById(s.getId()).orElse(null);
            } else if (s.getName() != null && !s.getName().isBlank()) {
                String name = s.getName().trim();
                skill = skillRepository.findByNameIgnoreCase(name)
                        .orElseGet(() -> skillRepository.save(new Skill(name, s.getCategory())));
            }

            if (skill != null && !resolved.contains(skill)) {
                resolved.add(skill);
            }
        }
        return resolved;
    }
}