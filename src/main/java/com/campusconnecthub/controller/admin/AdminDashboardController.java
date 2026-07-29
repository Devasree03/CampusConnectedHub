package com.campusconnecthub.controller.admin;

import com.campusconnecthub.dto.*;
import com.campusconnecthub.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'DEPARTMENT_ADMIN')")
public class AdminDashboardController {

    private final UserService userService;
    private final EventService eventService;
    private final AnnouncementService announcementService;
    private final OpportunityService opportunityService;

    public AdminDashboardController(UserService userService,
                                    EventService eventService,
                                    AnnouncementService announcementService,
                                    OpportunityService opportunityService) {
        this.userService = userService;
        this.eventService = eventService;
        this.announcementService = announcementService;
        this.opportunityService = opportunityService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        DashboardStatsDto stats = userService.getAdminDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/recent")
    public ResponseEntity<Map<String, Object>> getRecentActivities() {
        Map<String, Object> response = new HashMap<>();

        // Get 5 recent events
        List<EventDto> recentEvents = eventService.getAllEvents(null, 0, 5, null).getContent();
        response.put("events", recentEvents);

        // Get 5 recent announcements
        List<AnnouncementDto> recentAnnouncements = announcementService.getAllAnnouncements(null, 0, 5).getContent();
        response.put("announcements", recentAnnouncements);

        // Get 5 recent opportunities
        List<OpportunityDto> recentOpportunities = opportunityService.getAllOpportunities(null, null, 0, 5).getContent();
        response.put("opportunities", recentOpportunities);

        // Get 5 recent user registrations
        List<UserDto> recentUsers = userService.getRecentUsers();
        response.put("users", recentUsers);

        return ResponseEntity.ok(response);
    }
}
