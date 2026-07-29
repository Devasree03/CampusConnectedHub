package com.campusconnecthub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "club_members", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "club_id"})
})
public class ClubMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @Column(name = "joined_at", insertable = false, updatable = false)
    private LocalDateTime joinedAt;

    @PrePersist
    protected void onCreate() {
        if (this.joinedAt == null) {
            this.joinedAt = LocalDateTime.now();
        }
    }

    // Constructors
    public ClubMember() {}

    public ClubMember(Long id, User user, Club club, LocalDateTime joinedAt) {
        this.id = id;
        this.user = user;
        this.club = club;
        this.joinedAt = joinedAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Club getClub() { return club; }
    public void setClub(Club club) { this.club = club; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }

    // Builder
    public static ClubMemberBuilder builder() {
        return new ClubMemberBuilder();
    }

    public static class ClubMemberBuilder {
        private Long id;
        private User user;
        private Club club;
        private LocalDateTime joinedAt;

        public ClubMemberBuilder id(Long id) { this.id = id; return this; }
        public ClubMemberBuilder user(User user) { this.user = user; return this; }
        public ClubMemberBuilder club(Club club) { this.club = club; return this; }
        public ClubMemberBuilder joinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; return this; }

        public ClubMember build() {
            return new ClubMember(id, user, club, joinedAt);
        }
    }
}
