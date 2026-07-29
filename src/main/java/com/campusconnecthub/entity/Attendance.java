package com.campusconnecthub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"event_id", "user_id"})
})
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String status; // PRESENT, ABSENT

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marked_by")
    private User markedBy;

    @Column(name = "marked_at")
    private LocalDateTime markedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.markedAt = LocalDateTime.now();
    }

    // Constructors
    public Attendance() {}

    public Attendance(Long id, Event event, User user, String status, User markedBy, LocalDateTime markedAt) {
        this.id = id;
        this.event = event;
        this.user = user;
        this.status = status;
        this.markedBy = markedBy;
        this.markedAt = markedAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public User getMarkedBy() { return markedBy; }
    public void setMarkedBy(User markedBy) { this.markedBy = markedBy; }

    public LocalDateTime getMarkedAt() { return markedAt; }
    public void setMarkedAt(LocalDateTime markedAt) { this.markedAt = markedAt; }

    // Builder
    public static AttendanceBuilder builder() {
        return new AttendanceBuilder();
    }

    public static class AttendanceBuilder {
        private Long id;
        private Event event;
        private User user;
        private String status;
        private User markedBy;
        private LocalDateTime markedAt;

        public AttendanceBuilder id(Long id) { this.id = id; return this; }
        public AttendanceBuilder event(Event event) { this.event = event; return this; }
        public AttendanceBuilder user(User user) { this.user = user; return this; }
        public AttendanceBuilder status(String status) { this.status = status; return this; }
        public AttendanceBuilder markedBy(User markedBy) { this.markedBy = markedBy; return this; }
        public AttendanceBuilder markedAt(LocalDateTime markedAt) { this.markedAt = markedAt; return this; }

        public Attendance build() {
            return new Attendance(id, event, user, status, markedBy, markedAt);
        }
    }
}
