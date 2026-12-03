package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JpaRepository<Developer, Long> gives us save, findById, findAll,
 * deleteById, existsById, count... with ZERO SQL written.
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Derived queries: Spring builds SQL from the method name ───
    Optional<Developer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    List<Developer> findByNameContainingIgnoreCase(String name);

    // ─── Load a developer WITH skills in one query (avoids LazyInitializationException) ───
    @EntityGraph(attributePaths = {"skills"})
    Optional<Developer> findWithSkillsById(Long id);

    // ─── JPQL: developers who have a skill (case-insensitive) ───
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findBySkillName(@Param("skillName") String skillName);

    // ─── JOIN FETCH: all developers + skills in ONE query (fixes N+1) ───
    @Query("SELECT DISTINCT d FROM Developer d LEFT JOIN FETCH d.skills")
    List<Developer> findAllWithSkills();
}