package com.campusconnecthub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false)
    private String venue;

    @Column(name = "category")
    private String category; // Workshop, Tech Fest, Seminar, Hackathon, Cultural

    @Column(name = "department")
    private String department;

    @Column(name = "max_seats")
    private Integer maxSeats = 100;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "approval_status", nullable = false)
    private String approvalStatus = "APPROVED"; // PENDING, APPROVED, REJECTED

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "closed", nullable = false)
    private boolean closed = false;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.category == null) {
            this.category = "General";
        }
        if (this.maxSeats == null || this.maxSeats <= 0) {
            this.maxSeats = 100;
        }
        if (this.approvalStatus == null) {
            this.approvalStatus = "PENDING";
        }
    }

    // Constructors
    public Event() {}

    public Event(Long id, String title, String description, LocalDateTime date, String venue, String category, String department, Integer maxSeats, User createdBy, LocalDateTime createdAt, String approvalStatus, String rejectionReason, boolean closed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.venue = venue;
        this.category = category;
        this.department = department;
        this.maxSeats = maxSeats != null ? maxSeats : 100;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.approvalStatus = approvalStatus != null ? approvalStatus : "PENDING";
        this.rejectionReason = rejectionReason;
        this.closed = closed;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getMaxSeats() { return maxSeats; }
    public void setMaxSeats(Integer maxSeats) { this.maxSeats = maxSeats; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }

    // Builder
    public static EventBuilder builder() {
        return new EventBuilder();
    }

    public static class EventBuilder {
        private Long id;
        private String title;
        private String description;
        private LocalDateTime date;
        private String venue;
        private String category;
        private String department;
        private Integer maxSeats = 100;
        private User createdBy;
        private LocalDateTime createdAt;
        private String approvalStatus;
        private String rejectionReason;
        private boolean closed;

        public EventBuilder id(Long id) { this.id = id; return this; }
        public EventBuilder title(String title) { this.title = title; return this; }
        public EventBuilder description(String description) { this.description = description; return this; }
        public EventBuilder date(LocalDateTime date) { this.date = date; return this; }
        public EventBuilder venue(String venue) { this.venue = venue; return this; }
        public EventBuilder category(String category) { this.category = category; return this; }
        public EventBuilder department(String department) { this.department = department; return this; }
        public EventBuilder maxSeats(Integer maxSeats) { this.maxSeats = maxSeats; return this; }
        public EventBuilder createdBy(User createdBy) { this.createdBy = createdBy; return this; }
        public EventBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public EventBuilder approvalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; return this; }
        public EventBuilder rejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; return this; }
        public EventBuilder closed(boolean closed) { this.closed = closed; return this; }

        public Event build() {
            return new Event(id, title, description, date, venue, category, department, maxSeats, createdBy, createdAt, approvalStatus, rejectionReason, closed);
        }
    }
}
