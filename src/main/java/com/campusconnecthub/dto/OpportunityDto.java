package com.campusconnecthub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpportunityDto {
    @Positive(message = "ID must be positive")
    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Deadline is required")
    @FutureOrPresent(message = "Opportunity deadline cannot be in the past")
    private LocalDate deadline;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Department is required")
    private String department;

    @Positive(message = "Created By ID must be positive")
    private Long createdById;

    private LocalDateTime createdAt;
}
