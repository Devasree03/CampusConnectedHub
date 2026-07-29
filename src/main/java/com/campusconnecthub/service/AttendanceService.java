package com.campusconnecthub.service;

import com.campusconnecthub.dto.AttendanceDto;
import com.campusconnecthub.dto.EventAttendanceSummaryDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AttendanceService {
    Page<EventAttendanceSummaryDto> getEventsAttendanceSummaries(String search, String department, int page, int size, String adminUsername);
    EventAttendanceSummaryDto getEventAttendanceSummary(Long eventId, String adminUsername);
    List<AttendanceDto> getEventRegisteredStudentsAttendance(Long eventId, String adminUsername);
    AttendanceDto markAttendance(Long eventId, Long studentId, String status, String adminUsername);
    List<AttendanceDto> markBulkAttendance(Long eventId, List<Long> studentIds, String status, String adminUsername);
    String getStudentAttendanceStatus(Long eventId, Long userId);
}
