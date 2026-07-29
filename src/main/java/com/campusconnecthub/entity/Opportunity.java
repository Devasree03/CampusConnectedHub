package com.campusconnecthub.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "opportunities")
public class Opportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "company_name")
    private String companyName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private LocalDate deadline;

    @Column(nullable = false)
    private String category; // Internship, Hackathon, Placement, Competition, Full-Time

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
        if (this.companyName == null) {
            this.companyName = "Campus Drive";
        }
    }

    // Constructors
    public Opportunity() {}

    public Opportunity(Long id, String title, String companyName, String description, LocalDate deadline, String category, String department, User createdBy, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.companyName = companyName;
        this.description = description;
        this.deadline = deadline;
        this.category = category;
        this.department = department;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder
    public static OpportunityBuilder builder() {
        return new OpportunityBuilder();
    }

    public static class OpportunityBuilder {
        private Long id;
        private String title;
        private String companyName;
        private String description;
        private LocalDate deadline;
        private String category;
        private String department;
        private User createdBy;
        private LocalDateTime createdAt;

        public OpportunityBuilder id(Long id) { this.id = id; return this; }
        public OpportunityBuilder title(String title) { this.title = title; return this; }
        public OpportunityBuilder companyName(String companyName) { this.companyName = companyName; return this; }
        public OpportunityBuilder description(String description) { this.description = description; return this; }
        public OpportunityBuilder deadline(LocalDate deadline) { this.deadline = deadline; return this; }
        public OpportunityBuilder category(String category) { this.category = category; return this; }
        public OpportunityBuilder department(String department) { this.department = department; return this; }
        public OpportunityBuilder createdBy(User createdBy) { this.createdBy = createdBy; return this; }
        public OpportunityBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Opportunity build() {
            return new Opportunity(id, title, companyName, description, deadline, category, department, createdBy, createdAt);
        }
    }
}
