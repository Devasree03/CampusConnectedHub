package com.campusconnecthub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_registrations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "event_id"})
})
public class EventRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "status", nullable = false)
    private String status = "REGISTERED"; // REGISTERED, WAITLISTED

    @Column(name = "registered_at", insertable = false, updatable = false)
    private LocalDateTime registeredAt;

    @PrePersist
    protected void onCreate() {
        if (this.registeredAt == null) {
            this.registeredAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = "REGISTERED";
        }
    }

    // Constructors
    public EventRegistration() {}

    public EventRegistration(Long id, User user, Event event, String status, LocalDateTime registeredAt) {
        this.id = id;
        this.user = user;
        this.event = event;
        this.status = status != null ? status : "REGISTERED";
        this.registeredAt = registeredAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }

    // Builder
    public static EventRegistrationBuilder builder() {
        return new EventRegistrationBuilder();
    }

    public static class EventRegistrationBuilder {
        private Long id;
        private User user;
        private Event event;
        private String status = "REGISTERED";
        private LocalDateTime registeredAt;

        public EventRegistrationBuilder id(Long id) { this.id = id; return this; }
        public EventRegistrationBuilder user(User user) { this.user = user; return this; }
        public EventRegistrationBuilder event(Event event) { this.event = event; return this; }
        public EventRegistrationBuilder status(String status) { this.status = status; return this; }
        public EventRegistrationBuilder registeredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; return this; }

        public EventRegistration build() {
            return new EventRegistration(id, user, event, status, registeredAt);
        }
    }
}
