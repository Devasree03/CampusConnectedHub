package com.campusconnecthub.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class FeedbackDto {
    @Positive(message = "ID must be positive")
    private Long id;

    @NotNull(message = "Event ID is required")
    @Positive(message = "Event ID must be positive")
    private Long eventId;

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    private String studentName;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1 star")
    @Max(value = 5, message = "Rating cannot exceed 5 stars")
    private Integer rating;

    private String comment;
    private LocalDateTime createdAt;

    public FeedbackDto() {}

    public FeedbackDto(Long id, Long eventId, Long userId, String studentName, Integer rating, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.eventId = eventId;
        this.userId = userId;
        this.studentName = studentName;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static FeedbackDtoBuilder builder() {
        return new FeedbackDtoBuilder();
    }

    public static class FeedbackDtoBuilder {
        private Long id;
        private Long eventId;
        private Long userId;
        private String studentName;
        private Integer rating;
        private String comment;
        private LocalDateTime createdAt;

        public FeedbackDtoBuilder id(Long id) { this.id = id; return this; }
        public FeedbackDtoBuilder eventId(Long eventId) { this.eventId = eventId; return this; }
        public FeedbackDtoBuilder userId(Long userId) { this.userId = userId; return this; }
        public FeedbackDtoBuilder studentName(String studentName) { this.studentName = studentName; return this; }
        public FeedbackDtoBuilder rating(Integer rating) { this.rating = rating; return this; }
        public FeedbackDtoBuilder comment(String comment) { this.comment = comment; return this; }
        public FeedbackDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public FeedbackDto build() {
            return new FeedbackDto(id, eventId, userId, studentName, rating, comment, createdAt);
        }
    }
}
