package com.campusconnecthub.controller.admin;

import com.campusconnecthub.dto.EventDto;
import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.service.EventService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/events")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'DEPARTMENT_ADMIN')")
public class AdminEventController {

    private final EventService eventService;

    public AdminEventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<Page<EventDto>> getAllEvents(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "approvalStatus", required = false) String approvalStatus,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        Page<EventDto> events = eventService.getAllEvents(search, category, status, approvalStatus, date, department, page, size, adminUsername);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        EventDto event = eventService.getEventById(id, adminUsername);
        return ResponseEntity.ok(event);
    }

    @PostMapping
    public ResponseEntity<EventDto> createEvent(@Valid @RequestBody EventDto eventDto, Authentication authentication) {
        String adminUsername = authentication.getName();
        EventDto createdEvent = eventService.createEvent(eventDto, adminUsername);
        return new ResponseEntity<>(createdEvent, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDto> updateEvent(@PathVariable Long id, @Valid @RequestBody EventDto eventDto, Authentication authentication) {
        String adminUsername = authentication.getName();
        EventDto updatedEvent = eventService.updateEvent(id, eventDto, adminUsername);
        return ResponseEntity.ok(updatedEvent);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication.getName();
        eventService.deleteEvent(id, adminUsername);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/registrations")
    public ResponseEntity<Page<UserDto>> getEventRegistrations(
            @PathVariable Long id,
            @RequestParam(value = "status", required = false) String statusFilter,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Page<UserDto> registrations = eventService.getEventRegistrations(id, statusFilter, page, size);
        return ResponseEntity.ok(registrations);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<EventDto> approveEvent(@PathVariable Long id) {
        EventDto approved = eventService.approveEvent(id);
        return ResponseEntity.ok(approved);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<EventDto> rejectEvent(
            @PathVariable Long id,
            @RequestParam("reason") String reason) {
        EventDto rejected = eventService.rejectEvent(id, reason);
        return ResponseEntity.ok(rejected);
    }

    @PostMapping("/{id}/toggle-close")
    public ResponseEntity<EventDto> toggleEventClose(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        EventDto updated = eventService.toggleEventCloseStatus(id, adminUsername);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<java.util.List<com.campusconnecthub.dto.FeedbackDto>> getFeedbackForEvent(
            @PathVariable Long id,
            Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        java.util.List<com.campusconnecthub.dto.FeedbackDto> feedbacks = eventService.getFeedbackForEvent(id, adminUsername);
        return ResponseEntity.ok(feedbacks);
    }
}
