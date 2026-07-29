package com.campusconnecthub.dto;

public class AuthResponse {
    private String token;
    private String email;
    private String name;
    private String role;
    private Long userId;
    private String department;
    private String year;

    // Constructors
    public AuthResponse() {}

    public AuthResponse(String token, String email, String name, String role, Long userId, String department, String year) {
        this.token = token;
        this.email = email;
        this.name = name;
        this.role = role;
        this.userId = userId;
        this.department = department;
        this.year = year;
    }

    // Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    // Builder
    public static AuthResponseBuilder builder() {
        return new AuthResponseBuilder();
    }

    public static class AuthResponseBuilder {
        private String token;
        private String email;
        private String name;
        private String role;
        private Long userId;
        private String department;
        private String year;

        public AuthResponseBuilder token(String token) { this.token = token; return this; }
        public AuthResponseBuilder email(String email) { this.email = email; return this; }
        public AuthResponseBuilder name(String name) { this.name = name; return this; }
        public AuthResponseBuilder role(String role) { this.role = role; return this; }
        public AuthResponseBuilder userId(Long userId) { this.userId = userId; return this; }
        public AuthResponseBuilder department(String department) { this.department = department; return this; }
        public AuthResponseBuilder year(String year) { this.year = year; return this; }

        public AuthResponse build() {
            return new AuthResponse(token, email, name, role, userId, department, year);
        }
    }
}
