package com.campusconnecthub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceDto {
    @Positive(message = "ID must be positive")
    private Long id;

    @NotNull(message = "Event ID is required")
    @Positive(message = "Event ID must be positive")
    private Long eventId;

    private String eventTitle;

    @NotNull(message = "Student ID is required")
    @Positive(message = "Student ID must be positive")
    private Long studentId;

    private String studentName;

    @Email(message = "Student email must be valid")
    private String studentEmail;

    private String registerNumber;
    private String department;
    private String year;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "PRESENT|ABSENT|UNMARKED", message = "Status must be PRESENT, ABSENT or UNMARKED")
    private String status;

    private String markedByName;
    private LocalDateTime markedAt;
}
