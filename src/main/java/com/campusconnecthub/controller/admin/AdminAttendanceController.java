package com.campusconnecthub.controller.admin;

import com.campusconnecthub.dto.AttendanceDto;
import com.campusconnecthub.dto.AttendanceMarkRequest;
import com.campusconnecthub.dto.EventAttendanceSummaryDto;
import com.campusconnecthub.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/attendance")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'DEPARTMENT_ADMIN')")
public class AdminAttendanceController {

    private final AttendanceService attendanceService;

    public AdminAttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/events")
    public ResponseEntity<Page<EventAttendanceSummaryDto>> getEventsAttendanceSummaries(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        Page<EventAttendanceSummaryDto> summaries = attendanceService.getEventsAttendanceSummaries(search, department, page, size, adminUsername);
        return ResponseEntity.ok(summaries);
    }

    @GetMapping("/events/{eventId}")
    public ResponseEntity<List<AttendanceDto>> getEventRegisteredStudentsAttendance(
            @PathVariable Long eventId,
            Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        List<AttendanceDto> attendanceList = attendanceService.getEventRegisteredStudentsAttendance(eventId, adminUsername);
        return ResponseEntity.ok(attendanceList);
    }

    @GetMapping("/events/{eventId}/summary")
    public ResponseEntity<EventAttendanceSummaryDto> getEventAttendanceSummary(
            @PathVariable Long eventId,
            Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        EventAttendanceSummaryDto summary = attendanceService.getEventAttendanceSummary(eventId, adminUsername);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/mark")
    public ResponseEntity<AttendanceDto> markAttendance(
            @Valid @RequestBody AttendanceMarkRequest request,
            Authentication authentication) {
        String adminUsername = authentication.getName();
        AttendanceDto result = attendanceService.markAttendance(
                request.getEventId(),
                request.getStudentId(),
                request.getStatus(),
                adminUsername
        );
        return ResponseEntity.ok(result);
    }

    @PostMapping("/mark-bulk")
    public ResponseEntity<List<AttendanceDto>> markBulkAttendance(
            @Valid @RequestBody AttendanceMarkRequest request,
            Authentication authentication) {
        String adminUsername = authentication.getName();
        List<AttendanceDto> results = attendanceService.markBulkAttendance(
                request.getEventId(),
                request.getStudentIds(),
                request.getStatus(),
                adminUsername
        );
        return ResponseEntity.ok(results);
    }
}
