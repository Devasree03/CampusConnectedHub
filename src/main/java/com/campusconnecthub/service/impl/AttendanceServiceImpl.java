package com.campusconnecthub.service.impl;

import com.campusconnecthub.dto.AttendanceDto;
import com.campusconnecthub.dto.EventAttendanceSummaryDto;
import com.campusconnecthub.entity.Attendance;
import com.campusconnecthub.entity.Event;
import com.campusconnecthub.entity.EventRegistration;
import com.campusconnecthub.entity.StudentProfile;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.BadRequestException;
import com.campusconnecthub.exception.ForbiddenException;
import com.campusconnecthub.exception.ResourceNotFoundException;
import com.campusconnecthub.repository.*;
import com.campusconnecthub.service.AttendanceService;
import com.campusconnecthub.specification.EventSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EventRepository eventRepository;
    private final EventRegistrationRepository eventRegistrationRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository,
                                  EventRepository eventRepository,
                                  EventRegistrationRepository eventRegistrationRepository,
                                  UserRepository userRepository,
                                  StudentProfileRepository studentProfileRepository) {
        this.attendanceRepository = attendanceRepository;
        this.eventRepository = eventRepository;
        this.eventRegistrationRepository = eventRegistrationRepository;
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
    }

    @Override
    public Page<EventAttendanceSummaryDto> getEventsAttendanceSummaries(String search, String department, int page, int size, String adminUsername) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());

        User admin = null;
        if (adminUsername != null && !adminUsername.equals("anonymousUser")) {
            admin = userRepository.findByEmail(adminUsername).orElse(null);
        }

        if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
            department = admin.getDepartment();
        }

        Page<Event> events = eventRepository.findAll(
                EventSpecification.filterEvents(search, null, null, null, department),
                pageable
        );

        return events.map(this::buildEventAttendanceSummary);
    }

    @Override
    public EventAttendanceSummaryDto getEventAttendanceSummary(Long eventId, String adminUsername) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        validateAdminDepartmentAccess(event, adminUsername);
        return buildEventAttendanceSummary(event);
    }

    @Override
    public List<AttendanceDto> getEventRegisteredStudentsAttendance(Long eventId, String adminUsername) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        validateAdminDepartmentAccess(event, adminUsername);

        List<EventRegistration> registrations = eventRegistrationRepository.findByEventId(eventId);
        List<AttendanceDto> dtoList = new ArrayList<>();

        for (EventRegistration reg : registrations) {
            User student = reg.getUser();
            Optional<Attendance> attOpt = attendanceRepository.findByEventIdAndUserId(eventId, student.getId());
            Optional<StudentProfile> profileOpt = studentProfileRepository.findByUserId(student.getId());

            String registerNumber = profileOpt.map(StudentProfile::getRegisterNumber).orElse("N/A");

            AttendanceDto dto = AttendanceDto.builder()
                    .id(attOpt.map(Attendance::getId).orElse(null))
                    .eventId(event.getId())
                    .eventTitle(event.getTitle())
                    .studentId(student.getId())
                    .studentName(student.getName())
                    .studentEmail(student.getEmail())
                    .registerNumber(registerNumber)
                    .department(student.getDepartment())
                    .year(student.getYear())
                    .status(attOpt.map(Attendance::getStatus).orElse("UNMARKED"))
                    .markedByName(attOpt.map(a -> a.getMarkedBy() != null ? a.getMarkedBy().getName() : null).orElse(null))
                    .markedAt(attOpt.map(Attendance::getMarkedAt).orElse(null))
                    .build();

            dtoList.add(dto);
        }

        return dtoList;
    }

    @Override
    @Transactional
    public AttendanceDto markAttendance(Long eventId, Long studentId, String status, String adminUsername) {
        if (!"PRESENT".equalsIgnoreCase(status) && !"ABSENT".equalsIgnoreCase(status)) {
            throw new BadRequestException("Status must be either 'PRESENT' or 'ABSENT'.");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        // Requirement 2 & 8: Attendance works ONLY for students who have registered for the event
        if (!eventRegistrationRepository.existsByUserIdAndEventId(student.getId(), event.getId())) {
            throw new BadRequestException("Attendance can only be marked for registered students.");
        }

        User admin = userRepository.findByEmail(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUsername));

        validateAdminDepartmentAccess(event, adminUsername);

        String normalizedStatus = status.trim().toUpperCase();

        // Requirement 10: Prevent duplicate attendance records
        Attendance attendance = attendanceRepository.findByEventIdAndUserId(event.getId(), student.getId())
                .orElseGet(() -> Attendance.builder()
                        .event(event)
                        .user(student)
                        .build());

        attendance.setStatus(normalizedStatus);
        attendance.setMarkedBy(admin);

        Attendance saved = attendanceRepository.save(attendance);

        Optional<StudentProfile> profileOpt = studentProfileRepository.findByUserId(student.getId());
        String registerNumber = profileOpt.map(StudentProfile::getRegisterNumber).orElse("N/A");

        return AttendanceDto.builder()
                .id(saved.getId())
                .eventId(event.getId())
                .eventTitle(event.getTitle())
                .studentId(student.getId())
                .studentName(student.getName())
                .studentEmail(student.getEmail())
                .registerNumber(registerNumber)
                .department(student.getDepartment())
                .year(student.getYear())
                .status(saved.getStatus())
                .markedByName(admin.getName())
                .markedAt(saved.getMarkedAt())
                .build();
    }

    @Override
    @Transactional
    public List<AttendanceDto> markBulkAttendance(Long eventId, List<Long> studentIds, String status, String adminUsername) {
        if (studentIds == null || studentIds.isEmpty()) {
            throw new BadRequestException("Student IDs list cannot be empty.");
        }

        List<AttendanceDto> results = new ArrayList<>();
        for (Long studentId : studentIds) {
            results.add(markAttendance(eventId, studentId, status, adminUsername));
        }
        return results;
    }

    @Override
    public String getStudentAttendanceStatus(Long eventId, Long userId) {
        return attendanceRepository.findByEventIdAndUserId(eventId, userId)
                .map(Attendance::getStatus)
                .orElse("UNMARKED");
    }

    private EventAttendanceSummaryDto buildEventAttendanceSummary(Event event) {
        long totalRegistered = eventRegistrationRepository.countByEventId(event.getId());
        long totalPresent = attendanceRepository.countByEventIdAndStatus(event.getId(), "PRESENT");
        long totalAbsent = attendanceRepository.countByEventIdAndStatus(event.getId(), "ABSENT");
        long totalUnmarked = Math.max(0, totalRegistered - (totalPresent + totalAbsent));

        return EventAttendanceSummaryDto.builder()
                .eventId(event.getId())
                .eventTitle(event.getTitle())
                .eventDate(event.getDate())
                .venue(event.getVenue())
                .category(event.getCategory())
                .department(event.getDepartment())
                .totalRegistered(totalRegistered)
                .totalPresent(totalPresent)
                .totalAbsent(totalAbsent)
                .totalUnmarked(totalUnmarked)
                .build();
    }

    private void validateAdminDepartmentAccess(Event event, String adminUsername) {
        if (adminUsername == null || adminUsername.equals("anonymousUser")) return;
        User admin = userRepository.findByEmail(adminUsername).orElse(null);

        if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
            if (event.getDepartment() != null && !event.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                throw new ForbiddenException("Access denied: You can only manage attendance for your department's events.");
            }
        }
    }
}
