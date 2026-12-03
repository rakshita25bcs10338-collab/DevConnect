package com.devconnect.DevConnect.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Developer is a JPA entity mapped to the "developers" table.
 * Lecture 4: @Entity, @Id, @Column, lifecycle callbacks
 * Lecture 5: Many-to-Many with Skill, One-to-Many with Project
 */
@Entity
@Table(name = "developers")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) // hide Hibernate proxy internals from JSON
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // DB auto-increments the ID
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "phone_number", unique = true, length = 20)
    private String phoneNumber;

    @Column(length = 1000)
    private String bio;

    @Column(length = 100)
    private String city;

    @Column(name = "linkedin_url")
    private String linkedInURL;

    @Column(name = "github_url")
    private String githubInURL;

    @Column(name = "years_of_experience")
    private Double yearsOfExperience;

    // ─── Many-to-Many with Skill (owning side: defines the join table) ───
    // No cascade: deleting a developer must NOT delete shared skills like "Java"
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "developer_skills",
            joinColumns = @JoinColumn(name = "developer_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> skills = new ArrayList<>();

    // ─── One-to-Many with Project (inverse side) ───
    // @JsonIgnore prevents infinite recursion: Developer → Project → owner → Developer → ...
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Project> ownedProjects = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ─── Lifecycle Callbacks ───
    @PrePersist   // runs automatically before the first INSERT
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate    // runs automatically before every UPDATE
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ─── Constructors ───
    public Developer() {}   // required by JPA

    public Developer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Developer(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // ─── Helper ───
    public void addSkill(Skill skill) {
        if (skills == null) {
            skills = new ArrayList<>();
        }
        if (!skills.contains(skill)) {
            skills.add(skill);
        }
    }

    // ─── Getters and Setters ───
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getLinkedInURL() { return linkedInURL; }
    public void setLinkedInURL(String linkedInURL) { this.linkedInURL = linkedInURL; }

    public String getGithubInURL() { return githubInURL; }
    public void setGithubInURL(String githubInURL) { this.githubInURL = githubInURL; }

    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }

    public List<Skill> getSkills() { return skills; }
    public void setSkills(List<Skill> skills) {
        this.skills = (skills == null) ? new ArrayList<>() : skills;
    }

    public List<Project> getOwnedProjects() { return ownedProjects; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}