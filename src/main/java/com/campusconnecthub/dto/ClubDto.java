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
public class ClubDto {
    @Positive(message = "ID must be positive")
    private Long id;

    @NotBlank(message = "Club name is required")
    private String clubName;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Department is required")
    private String department;

    @Positive(message = "Created By ID must be positive")
    private Long createdById;

    private long memberCount;
    private boolean isJoined;
    private LocalDateTime createdAt;
}
