package com.campusconnecthub.controller;

import com.campusconnecthub.dto.EventDto;
import com.campusconnecthub.service.EventService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<Page<EventDto>> getAllEvents(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Authentication authentication) {
        String currentUsername = authentication != null ? authentication.getName() : null;
        Page<EventDto> events = eventService.getAllEvents(search, category, status, date, page, size, currentUsername);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id, Authentication authentication) {
        String currentUsername = authentication != null ? authentication.getName() : null;
        EventDto event = eventService.getEventById(id, currentUsername);
        return ResponseEntity.ok(event);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventDto> createEvent(@Valid @RequestBody EventDto eventDto, Authentication authentication) {
        String adminUsername = authentication.getName();
        EventDto createdEvent = eventService.createEvent(eventDto, adminUsername);
        return new ResponseEntity<>(createdEvent, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventDto> updateEvent(@PathVariable Long id, @Valid @RequestBody EventDto eventDto) {
        EventDto updatedEvent = eventService.updateEvent(id, eventDto);
        return ResponseEntity.ok(updatedEvent);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/register")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> registerForEvent(@PathVariable Long id, Authentication authentication) {
        String studentUsername = authentication.getName();
        eventService.registerForEvent(id, studentUsername);
        return ResponseEntity.ok("Successfully registered for the event");
    }

    @PostMapping("/{id}/waitlist")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> joinWaitlist(@PathVariable Long id, Authentication authentication) {
        String studentUsername = authentication.getName();
        eventService.joinWaitlist(id, studentUsername);
        return ResponseEntity.ok("Successfully joined the waitlist for the event");
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> cancelEventRegistration(@PathVariable Long id, Authentication authentication) {
        String studentUsername = authentication.getName();
        eventService.cancelEventRegistration(id, studentUsername);
        return ResponseEntity.ok("Successfully cancelled registration for the event");
    }

    @PostMapping("/{id}/feedback")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<com.campusconnecthub.dto.FeedbackDto> submitFeedback(
            @PathVariable Long id,
            @Valid @RequestBody com.campusconnecthub.dto.FeedbackDto feedbackDto,
            Authentication authentication) {
        String studentUsername = authentication.getName();
        com.campusconnecthub.dto.FeedbackDto saved = eventService.submitOrUpdateFeedback(id, feedbackDto, studentUsername);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<java.util.List<com.campusconnecthub.dto.FeedbackDto>> getPublicFeedback(@PathVariable Long id) {
        java.util.List<com.campusconnecthub.dto.FeedbackDto> feedbacks = eventService.getPublicFeedback(id);
        return ResponseEntity.ok(feedbacks);
    }
}
