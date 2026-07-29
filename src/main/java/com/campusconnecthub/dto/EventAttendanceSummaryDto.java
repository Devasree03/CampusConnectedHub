package com.campusconnecthub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventAttendanceSummaryDto {
    private Long eventId;
    private String eventTitle;
    private LocalDateTime eventDate;
    private String venue;
    private String category;
    private String department;
    private long totalRegistered;
    private long totalPresent;
    private long totalAbsent;
    private long totalUnmarked;
}
