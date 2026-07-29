package com.campusconnecthub.controller.admin;

import com.campusconnecthub.dto.AnnouncementDto;
import com.campusconnecthub.service.AnnouncementService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/announcements")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'DEPARTMENT_ADMIN')")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    public AdminAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ResponseEntity<Page<AnnouncementDto>> getAllAnnouncements(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        Page<AnnouncementDto> announcements = announcementService.getAllAnnouncements(search, category, department, page, size, adminUsername);
        return ResponseEntity.ok(announcements);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnnouncementDto> getAnnouncementById(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        AnnouncementDto announcement = announcementService.getAnnouncementById(id, adminUsername);
        return ResponseEntity.ok(announcement);
    }

    @PostMapping
    public ResponseEntity<AnnouncementDto> createAnnouncement(@Valid @RequestBody AnnouncementDto announcementDto, Authentication authentication) {
        String adminUsername = authentication.getName();
        AnnouncementDto createdAnnouncement = announcementService.createAnnouncement(announcementDto, adminUsername);
        return new ResponseEntity<>(createdAnnouncement, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnnouncementDto> updateAnnouncement(@PathVariable Long id, @Valid @RequestBody AnnouncementDto announcementDto, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        AnnouncementDto updatedAnnouncement = announcementService.updateAnnouncement(id, announcementDto, adminUsername);
        return ResponseEntity.ok(updatedAnnouncement);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        announcementService.deleteAnnouncement(id, adminUsername);
        return ResponseEntity.noContent().build();
    }
}
