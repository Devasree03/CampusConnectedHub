package com.campusconnecthub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "email")
    private String email;

    @Column(name = "register_number")
    private String registerNumber;

    @Column(name = "department")
    private String department;

    @Column(name = "year_of_study")
    private String yearOfStudy;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "profile_photo_path")
    private String profilePhotoPath;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Constructors
    public StudentProfile() {}

    public StudentProfile(Long id, User user, String fullName, String email, String registerNumber,
                          String department, String yearOfStudy, String phoneNumber,
                          String profilePhotoPath, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.fullName = fullName;
        this.email = email;
        this.registerNumber = registerNumber;
        this.department = department;
        this.yearOfStudy = yearOfStudy;
        this.phoneNumber = phoneNumber;
        this.profilePhotoPath = profilePhotoPath;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRegisterNumber() { return registerNumber; }
    public void setRegisterNumber(String registerNumber) { this.registerNumber = registerNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(String yearOfStudy) { this.yearOfStudy = yearOfStudy; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getProfilePhotoPath() { return profilePhotoPath; }
    public void setProfilePhotoPath(String profilePhotoPath) { this.profilePhotoPath = profilePhotoPath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Builder Pattern
    public static StudentProfileBuilder builder() {
        return new StudentProfileBuilder();
    }

    public static class StudentProfileBuilder {
        private Long id;
        private User user;
        private String fullName;
        private String email;
        private String registerNumber;
        private String department;
        private String yearOfStudy;
        private String phoneNumber;
        private String profilePhotoPath;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public StudentProfileBuilder id(Long id) { this.id = id; return this; }
        public StudentProfileBuilder user(User user) { this.user = user; return this; }
        public StudentProfileBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public StudentProfileBuilder email(String email) { this.email = email; return this; }
        public StudentProfileBuilder registerNumber(String registerNumber) { this.registerNumber = registerNumber; return this; }
        public StudentProfileBuilder department(String department) { this.department = department; return this; }
        public StudentProfileBuilder yearOfStudy(String yearOfStudy) { this.yearOfStudy = yearOfStudy; return this; }
        public StudentProfileBuilder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
        public StudentProfileBuilder profilePhotoPath(String profilePhotoPath) { this.profilePhotoPath = profilePhotoPath; return this; }
        public StudentProfileBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public StudentProfileBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public StudentProfile build() {
            return new StudentProfile(id, user, fullName, email, registerNumber, department, yearOfStudy,
                    phoneNumber, profilePhotoPath, createdAt, updatedAt);
        }
    }
}
