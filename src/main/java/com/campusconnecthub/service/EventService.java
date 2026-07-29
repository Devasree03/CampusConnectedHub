package com.campusconnecthub.service;

import com.campusconnecthub.dto.EventDto;
import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.dto.FeedbackDto;
import org.springframework.data.domain.Page;
import java.util.List;

public interface EventService {
    Page<EventDto> getAllEvents(String search, String category, String status, String approvalStatus, String date, String department, int page, int size, String currentUsername);

    default Page<EventDto> getAllEvents(String search, String category, String status, String date, String department, int page, int size, String currentUsername) {
        return getAllEvents(search, category, status, null, date, department, page, size, currentUsername);
    }

    default Page<EventDto> getAllEvents(String search, String category, String status, String date, int page, int size, String currentUsername) {
        return getAllEvents(search, category, status, null, date, null, page, size, currentUsername);
    }

    default Page<EventDto> getAllEvents(String search, int page, int size, String currentUsername) {
        return getAllEvents(search, null, null, null, null, null, page, size, currentUsername);
    }

    EventDto getEventById(Long id, String currentUsername);
    EventDto createEvent(EventDto eventDto, String adminUsername);
    EventDto updateEvent(Long id, EventDto eventDto);
    EventDto updateEvent(Long id, EventDto eventDto, String adminUsername);
    void deleteEvent(Long id);
    void deleteEvent(Long id, String adminUsername);
    void registerForEvent(Long eventId, String studentUsername);
    void joinWaitlist(Long eventId, String studentUsername);
    void cancelEventRegistration(Long eventId, String studentUsername);
    Page<UserDto> getEventRegistrations(Long eventId, String statusFilter, int page, int size);
    EventDto approveEvent(Long id);
    EventDto rejectEvent(Long id, String reason);
    FeedbackDto submitOrUpdateFeedback(Long eventId, FeedbackDto feedbackDto, String studentUsername);
    List<FeedbackDto> getPublicFeedback(Long eventId);
    List<FeedbackDto> getFeedbackForEvent(Long eventId, String adminUsername);
    EventDto toggleEventCloseStatus(Long id, String adminUsername);

    default Page<UserDto> getEventRegistrations(Long eventId, int page, int size) {
        return getEventRegistrations(eventId, "ALL", page, size);
    }
}
