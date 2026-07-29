package com.campusconnecthub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementDto {
    @Positive(message = "ID must be positive")
    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Department is required")
    private String department;

    @Positive(message = "Created By ID must be positive")
    private Long createdById;

    private String createdByName;
    private LocalDateTime createdAt;
}
