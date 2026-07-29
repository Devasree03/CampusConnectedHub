package com.campusconnecthub.service.impl;

import com.campusconnecthub.dto.EventDto;
import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.entity.Attendance;
import com.campusconnecthub.entity.Event;
import com.campusconnecthub.entity.EventRegistration;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.BadRequestException;
import com.campusconnecthub.exception.DuplicateRegistrationException;
import com.campusconnecthub.exception.ForbiddenException;
import com.campusconnecthub.exception.ResourceNotFoundException;
import com.campusconnecthub.repository.AttendanceRepository;
import com.campusconnecthub.repository.EventRegistrationRepository;
import com.campusconnecthub.repository.EventRepository;
import com.campusconnecthub.repository.UserRepository;
import com.campusconnecthub.service.EventService;
import com.campusconnecthub.specification.EventSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnecthub.dto.FeedbackDto;
import com.campusconnecthub.entity.Feedback;
import com.campusconnecthub.repository.FeedbackRepository;
import java.util.List;
import java.util.stream.Collectors;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final EventRegistrationRepository eventRegistrationRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeedbackRepository feedbackRepository;

    public EventServiceImpl(EventRepository eventRepository,
                            EventRegistrationRepository eventRegistrationRepository,
                            UserRepository userRepository,
                            AttendanceRepository attendanceRepository,
                            FeedbackRepository feedbackRepository) {
        this.eventRepository = eventRepository;
        this.eventRegistrationRepository = eventRegistrationRepository;
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Override
    public Page<EventDto> getAllEvents(String search, String category, String status, String approvalStatus, String date, String department, int page, int size, String currentUsername) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").ascending());

        User currentUser = null;
        if (currentUsername != null && !currentUsername.equals("anonymousUser")) {
            currentUser = userRepository.findByEmail(currentUsername).orElse(null);
        }

        // Student and guest role enforcement
        if (currentUser == null || "ROLE_STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            approvalStatus = "APPROVED"; // Students can only see approved events
        } else if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            department = currentUser.getDepartment();
            // Department Admins see their own department's events in any status
        }

        Page<Event> eventPage = eventRepository.findAll(
                EventSpecification.filterEvents(search, category, status, approvalStatus, date, department),
                pageable
        );

        final User userRef = currentUser;
        return eventPage.map(event -> mapToDto(event, userRef));
    }

    @Override
    public EventDto getEventById(Long id, String currentUsername) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        User user = null;
        if (currentUsername != null && !currentUsername.equals("anonymousUser")) {
            user = userRepository.findByEmail(currentUsername).orElse(null);
        }

        if (user == null || "ROLE_STUDENT".equalsIgnoreCase(user.getRole())) {
            if (!"APPROVED".equalsIgnoreCase(event.getApprovalStatus())) {
                throw new ResourceNotFoundException("Event not found with id: " + id);
            }
        } else if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(user.getRole())) {
            if (event.getDepartment() != null && !event.getDepartment().equalsIgnoreCase(user.getDepartment())) {
                throw new ForbiddenException("Access denied: Event belongs to another department.");
            }
        }
        return mapToDto(event, user);
    }

    @Override
    @Transactional
    public EventDto createEvent(EventDto eventDto, String adminUsername) {
        User creator = userRepository.findByEmail(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUsername));

        String department = eventDto.getDepartment();
        if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(creator.getRole())) {
            department = creator.getDepartment();
        } else if (department == null || department.trim().isEmpty()) {
            department = creator.getDepartment() != null ? creator.getDepartment() : "General";
        }

        int maxSeats = (eventDto.getMaxSeats() != null && eventDto.getMaxSeats() > 0) ? eventDto.getMaxSeats() : 100;

        String approvalStatus = "APPROVED";
        if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(creator.getRole())) {
            approvalStatus = "PENDING";
        }

        Event event = Event.builder()
                .title(eventDto.getTitle())
                .description(eventDto.getDescription())
                .date(eventDto.getDate())
                .venue(eventDto.getVenue())
                .category(eventDto.getCategory() != null ? eventDto.getCategory() : "General")
                .department(department)
                .maxSeats(maxSeats)
                .createdBy(creator)
                .approvalStatus(approvalStatus)
                .build();

        Event savedEvent = eventRepository.save(event);
        return mapToDto(savedEvent, creator);
    }

    @Override
    @Transactional
    public EventDto updateEvent(Long id, EventDto eventDto) {
        return updateEvent(id, eventDto, null);
    }

    @Override
    @Transactional
    public EventDto updateEvent(Long id, EventDto eventDto, String adminUsername) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        if (adminUsername != null) {
            User admin = userRepository.findByEmail(adminUsername).orElse(null);
            if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
                if (event.getDepartment() != null && !event.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                    throw new ForbiddenException("Access denied: Cannot update event belonging to another department.");
                }
            }
        }

        event.setTitle(eventDto.getTitle());
        event.setDescription(eventDto.getDescription());
        event.setDate(eventDto.getDate());
        event.setVenue(eventDto.getVenue());
        if (eventDto.getCategory() != null) {
            event.setCategory(eventDto.getCategory());
        }
        if (eventDto.getDepartment() != null && !eventDto.getDepartment().trim().isEmpty()) {
            event.setDepartment(eventDto.getDepartment());
        }
        if (eventDto.getMaxSeats() != null && eventDto.getMaxSeats() > 0) {
            event.setMaxSeats(eventDto.getMaxSeats());
        }

        if ("REJECTED".equalsIgnoreCase(event.getApprovalStatus())) {
            event.setApprovalStatus("PENDING");
            event.setRejectionReason(null);
        }

        Event updatedEvent = eventRepository.save(event);
        return mapToDto(updatedEvent, null);
    }

    @Override
    @Transactional
    public void deleteEvent(Long id) {
        deleteEvent(id, null);
    }

    @Override
    @Transactional
    public void deleteEvent(Long id, String adminUsername) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        if (adminUsername != null) {
            User admin = userRepository.findByEmail(adminUsername).orElse(null);
            if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
                if (event.getDepartment() != null && !event.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                    throw new ForbiddenException("Access denied: Cannot delete event belonging to another department.");
                }
            }
        }
        eventRepository.delete(event);
    }

    @Override
    @Transactional
    public void registerForEvent(Long eventId, String studentUsername) {
        User student = userRepository.findByEmail(studentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentUsername));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (event.isClosed()) {
            throw new BadRequestException("Registration is closed for this event.");
        }

        if (!"APPROVED".equalsIgnoreCase(event.getApprovalStatus())) {
            throw new BadRequestException("Cannot register for an event that is not approved.");
        }

        Optional<EventRegistration> existingReg = eventRegistrationRepository.findByUserIdAndEventId(student.getId(), event.getId());
        if (existingReg.isPresent()) {
            String status = existingReg.get().getStatus();
            if ("REGISTERED".equalsIgnoreCase(status)) {
                throw new DuplicateRegistrationException("You are already registered for this event.");
            } else if ("WAITLISTED".equalsIgnoreCase(status)) {
                throw new DuplicateRegistrationException("You are already on the waitlist for this event.");
            }
        }

        long registeredCount = eventRegistrationRepository.countByEventIdAndStatus(event.getId(), "REGISTERED");
        int maxSeats = (event.getMaxSeats() != null && event.getMaxSeats() > 0) ? event.getMaxSeats() : 100;

        if (registeredCount >= maxSeats) {
            throw new BadRequestException("Event is full. Please join the waitlist.");
        }

        EventRegistration registration = existingReg.orElseGet(() -> EventRegistration.builder()
                .user(student)
                .event(event)
                .build());

        registration.setStatus("REGISTERED");
        eventRegistrationRepository.save(registration);
    }

    @Override
    @Transactional
    public void joinWaitlist(Long eventId, String studentUsername) {
        User student = userRepository.findByEmail(studentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentUsername));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (event.isClosed()) {
            throw new BadRequestException("Waitlist registration is closed for this event.");
        }

        if (!"APPROVED".equalsIgnoreCase(event.getApprovalStatus())) {
            throw new BadRequestException("Cannot register for an event that is not approved.");
        }

        Optional<EventRegistration> existingReg = eventRegistrationRepository.findByUserIdAndEventId(student.getId(), event.getId());
        if (existingReg.isPresent()) {
            String status = existingReg.get().getStatus();
            if ("REGISTERED".equalsIgnoreCase(status)) {
                throw new DuplicateRegistrationException("You are already registered for this event.");
            } else if ("WAITLISTED".equalsIgnoreCase(status)) {
                throw new DuplicateRegistrationException("You are already on the waitlist for this event.");
            }
        }

        EventRegistration registration = existingReg.orElseGet(() -> EventRegistration.builder()
                .user(student)
                .event(event)
                .build());

        registration.setStatus("WAITLISTED");
        eventRegistrationRepository.save(registration);
    }

    @Override
    @Transactional
    public void cancelEventRegistration(Long eventId, String studentUsername) {
        User student = userRepository.findByEmail(studentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentUsername));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (event.isClosed()) {
            throw new BadRequestException("Registration cancellation is not allowed because the event is closed.");
        }

        // Requirement 2 & 7: Students cannot cancel registration after the event has started or ended
        if (LocalDateTime.now().isAfter(event.getDate())) {
            throw new BadRequestException("Registration cancellation is not allowed after the event has started.");
        }

        EventRegistration registration = eventRegistrationRepository.findByUserIdAndEventId(student.getId(), eventId)
                .orElseThrow(() -> new BadRequestException("You do not have an active registration or waitlist entry for this event."));

        // Requirement 10: Prevent duplicate cancellation requests
        if ("CANCELLED".equalsIgnoreCase(registration.getStatus())) {
            throw new BadRequestException("Registration is already cancelled.");
        }

        String previousStatus = registration.getStatus();
        registration.setStatus("CANCELLED");
        eventRegistrationRepository.save(registration);

        // Requirement 6: Automatic FIFO Waitlist Promotion
        if ("REGISTERED".equalsIgnoreCase(previousStatus)) {
            Optional<EventRegistration> oldestWaitlist = eventRegistrationRepository.findFirstByEventIdAndStatusOrderByRegisteredAtAsc(eventId, "WAITLISTED");
            if (oldestWaitlist.isPresent()) {
                EventRegistration promotedStudent = oldestWaitlist.get();
                promotedStudent.setStatus("REGISTERED");
                eventRegistrationRepository.save(promotedStudent);
            }
        }
    }

    @Override
    public Page<UserDto> getEventRegistrations(Long eventId, String statusFilter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("registeredAt").descending());
        Page<EventRegistration> registrations;

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
            registrations = eventRegistrationRepository.findByEventIdAndStatus(eventId, statusFilter.trim().toUpperCase(), pageable);
        } else {
            registrations = eventRegistrationRepository.findByEventId(eventId, pageable);
        }

        return registrations.map(reg -> UserDto.builder()
                .id(reg.getUser().getId())
                .name(reg.getUser().getName())
                .email(reg.getUser().getEmail())
                .role(reg.getUser().getRole())
                .department(reg.getUser().getDepartment())
                .year(reg.getUser().getYear())
                .enabled(reg.getUser().getEnabled())
                .status(reg.getStatus())
                .createdAt(reg.getRegisteredAt())
                .build());
    }

    private EventDto mapToDto(Event event, User currentUser) {
        int maxSeats = (event.getMaxSeats() != null && event.getMaxSeats() > 0) ? event.getMaxSeats() : 100;
        long regCount = eventRegistrationRepository.countByEventIdAndStatus(event.getId(), "REGISTERED");
        long waitCount = eventRegistrationRepository.countByEventIdAndStatus(event.getId(), "WAITLISTED");
        long availableSeats = Math.max(0, maxSeats - regCount);
        boolean isFull = availableSeats <= 0;

        boolean isRegistered = false;
        String userRegistrationStatus = "NONE";
        String attendanceStatus = "UNMARKED";

        if (currentUser != null && currentUser.getId() != null) {
            Optional<EventRegistration> regOpt = eventRegistrationRepository.findByUserIdAndEventId(currentUser.getId(), event.getId());
            if (regOpt.isPresent()) {
                userRegistrationStatus = regOpt.get().getStatus();
                if ("REGISTERED".equalsIgnoreCase(userRegistrationStatus)) {
                    isRegistered = true;
                    attendanceStatus = attendanceRepository.findByEventIdAndUserId(event.getId(), currentUser.getId())
                            .map(Attendance::getStatus)
                            .orElse("UNMARKED");
                }
            }
        }

        Double avgRating = feedbackRepository.getAverageRatingForEvent(event.getId());
        Long fbCount = feedbackRepository.getFeedbackCountForEvent(event.getId());
        if (avgRating == null) {
            avgRating = 0.0;
        }

        boolean canSubmitFeedback = false;
        FeedbackDto userFeedbackDto = null;

        if (currentUser != null && "ROLE_STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            boolean attended = "PRESENT".equalsIgnoreCase(attendanceStatus);
            if (attended && !event.isClosed()) {
                canSubmitFeedback = true;
            }

            Optional<Feedback> existingFeedback = feedbackRepository.findByUserIdAndEventId(currentUser.getId(), event.getId());
            if (existingFeedback.isPresent()) {
                Feedback fb = existingFeedback.get();
                userFeedbackDto = FeedbackDto.builder()
                        .id(fb.getId())
                        .eventId(fb.getEvent().getId())
                        .userId(fb.getUser().getId())
                        .studentName(fb.getUser().getName())
                        .rating(fb.getRating())
                        .comment(fb.getComment())
                        .createdAt(fb.getCreatedAt())
                        .build();
            }
        }

        return EventDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .date(event.getDate())
                .venue(event.getVenue())
                .category(event.getCategory())
                .department(event.getDepartment())
                .maxSeats(maxSeats)
                .createdById(event.getCreatedBy() != null ? event.getCreatedBy().getId() : null)
                .createdByName(event.getCreatedBy() != null ? event.getCreatedBy().getName() : "Admin")
                .isRegistered(isRegistered)
                .userRegistrationStatus(userRegistrationStatus)
                .attendanceStatus(attendanceStatus)
                .registrationCount(regCount)
                .waitlistedCount(waitCount)
                .availableSeats(availableSeats)
                .isFull(isFull)
                .approvalStatus(event.getApprovalStatus())
                .rejectionReason(event.getRejectionReason())
                .closed(event.isClosed())
                .averageRating(Math.round(avgRating * 10.0) / 10.0)
                .feedbackCount(fbCount != null ? fbCount : 0L)
                .canSubmitFeedback(canSubmitFeedback)
                .userFeedback(userFeedbackDto)
                .createdAt(event.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public EventDto approveEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        event.setApprovalStatus("APPROVED");
        event.setRejectionReason(null);
        Event saved = eventRepository.save(event);
        return mapToDto(saved, null);
    }

    @Override
    @Transactional
    public EventDto rejectEvent(Long id, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new BadRequestException("Rejection reason is mandatory.");
        }
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        event.setApprovalStatus("REJECTED");
        event.setRejectionReason(reason.trim());
        Event saved = eventRepository.save(event);
        return mapToDto(saved, null);
    }

    @Override
    @Transactional
    public FeedbackDto submitOrUpdateFeedback(Long eventId, FeedbackDto feedbackDto, String studentUsername) {
        User student = userRepository.findByEmail(studentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentUsername));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (event.isClosed()) {
            throw new BadRequestException("Cannot submit or modify feedback because this event is closed.");
        }

        // Check if student attended
        boolean attended = attendanceRepository.findByEventIdAndUserId(event.getId(), student.getId())
                .map(a -> "PRESENT".equalsIgnoreCase(a.getStatus()))
                .orElse(false);

        if (!attended) {
            throw new BadRequestException("Only students who attended the event can submit feedback.");
        }

        if (feedbackDto.getRating() == null || feedbackDto.getRating() < 1 || feedbackDto.getRating() > 5) {
            throw new BadRequestException("Rating must be between 1 and 5 stars.");
        }

        Optional<Feedback> existing = feedbackRepository.findByUserIdAndEventId(student.getId(), event.getId());
        Feedback feedback;
        if (existing.isPresent()) {
            feedback = existing.get();
            feedback.setRating(feedbackDto.getRating());
            feedback.setComment(feedbackDto.getComment());
        } else {
            feedback = Feedback.builder()
                    .event(event)
                    .user(student)
                    .rating(feedbackDto.getRating())
                    .comment(feedbackDto.getComment())
                    .build();
        }

        Feedback saved = feedbackRepository.save(feedback);
        return FeedbackDto.builder()
                .id(saved.getId())
                .eventId(saved.getEvent().getId())
                .userId(saved.getUser().getId())
                .studentName(saved.getUser().getName())
                .rating(saved.getRating())
                .comment(saved.getComment())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Override
    public List<FeedbackDto> getPublicFeedback(Long eventId) {
        List<Feedback> feedbacks = feedbackRepository.findByEventId(eventId);
        return feedbacks.stream().map(fb -> FeedbackDto.builder()
                .id(fb.getId())
                .eventId(fb.getEvent().getId())
                .userId(fb.getUser().getId())
                .studentName(fb.getUser().getName())
                .rating(fb.getRating())
                .comment(fb.getComment())
                .createdAt(fb.getCreatedAt())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public List<FeedbackDto> getFeedbackForEvent(Long eventId, String adminUsername) {
        User admin = userRepository.findByEmail(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUsername));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
            if (event.getDepartment() != null && !event.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                throw new ForbiddenException("Access denied: Event belongs to another department.");
            }
        }

        List<Feedback> feedbacks = feedbackRepository.findByEventId(eventId);
        return feedbacks.stream().map(fb -> FeedbackDto.builder()
                .id(fb.getId())
                .eventId(fb.getEvent().getId())
                .userId(fb.getUser().getId())
                .studentName(fb.getUser().getName())
                .rating(fb.getRating())
                .comment(fb.getComment())
                .createdAt(fb.getCreatedAt())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EventDto toggleEventCloseStatus(Long id, String adminUsername) {
        User admin = userRepository.findByEmail(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUsername));

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
            if (event.getDepartment() != null && !event.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                throw new ForbiddenException("Access denied: Event belongs to another department.");
            }
        }

        event.setClosed(!event.isClosed());
        Event saved = eventRepository.save(event);
        return mapToDto(saved, admin);
    }
}
