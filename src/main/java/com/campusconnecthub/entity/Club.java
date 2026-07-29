package com.campusconnecthub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "clubs")
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "club_name", nullable = false, unique = true)
    private String clubName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "category")
    private String category; // Technical, Creative, Robotics, General

    @Column(name = "department")
    private String department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.category == null) {
            this.category = "General";
        }
    }

    // Constructors
    public Club() {}

    public Club(Long id, String clubName, String description, String category, String department, User createdBy, LocalDateTime createdAt) {
        this.id = id;
        this.clubName = clubName;
        this.description = description;
        this.category = category;
        this.department = department;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder
    public static ClubBuilder builder() {
        return new ClubBuilder();
    }

    public static class ClubBuilder {
        private Long id;
        private String clubName;
        private String description;
        private String category;
        private String department;
        private User createdBy;
        private LocalDateTime createdAt;

        public ClubBuilder id(Long id) { this.id = id; return this; }
        public ClubBuilder clubName(String clubName) { this.clubName = clubName; return this; }
        public ClubBuilder description(String description) { this.description = description; return this; }
        public ClubBuilder category(String category) { this.category = category; return this; }
        public ClubBuilder department(String department) { this.department = department; return this; }
        public ClubBuilder createdBy(User createdBy) { this.createdBy = createdBy; return this; }
        public ClubBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Club build() {
            return new Club(id, clubName, description, category, department, createdBy, createdAt);
        }
    }
}
