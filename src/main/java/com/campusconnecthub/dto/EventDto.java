package com.campusconnecthub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventDto {
    @Positive(message = "ID must be positive")
    private Long id;

    @NotBlank(message = "Event title is required")
    private String title;

    @NotBlank(message = "Event description is required")
    private String description;

    @NotNull(message = "Event date is required")
    @FutureOrPresent(message = "Event date cannot be in the past")
    private LocalDateTime date;

    @NotBlank(message = "Event venue is required")
    private String venue;

    private String category;

    @NotBlank(message = "Department is required")
    private String department;

    @NotNull(message = "Event capacity is required")
    @Positive(message = "Event capacity must be greater than zero")
    private Integer maxSeats;

    @Positive(message = "Created By ID must be positive")
    private Long createdById;

    private String createdByName;
    private boolean isRegistered;
    private String attendanceStatus; // PRESENT, ABSENT, UNMARKED
    private String userRegistrationStatus; // REGISTERED, WAITLISTED, NONE
    private long registrationCount; // Active registered count
    private long waitlistedCount; // Waitlisted count
    private long availableSeats; // Remaining seats
    private boolean isFull;
    private String approvalStatus;
    private String rejectionReason;
    private boolean closed;
    private Double averageRating;
    private Long feedbackCount;
    private boolean canSubmitFeedback;
    private FeedbackDto userFeedback;
    private LocalDateTime createdAt;
}
