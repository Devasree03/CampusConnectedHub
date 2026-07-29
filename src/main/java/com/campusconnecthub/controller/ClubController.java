package com.campusconnecthub.controller;

import com.campusconnecthub.dto.ClubDto;
import com.campusconnecthub.service.ClubService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    @GetMapping
    public ResponseEntity<Page<ClubDto>> getAllClubs(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Authentication authentication) {
        String currentUsername = authentication != null ? authentication.getName() : null;
        Page<ClubDto> clubs = clubService.getAllClubs(search, category, page, size, currentUsername);
        return ResponseEntity.ok(clubs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubDto> getClubById(@PathVariable Long id, Authentication authentication) {
        String currentUsername = authentication != null ? authentication.getName() : null;
        ClubDto club = clubService.getClubById(id, currentUsername);
        return ResponseEntity.ok(club);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClubDto> createClub(@Valid @RequestBody ClubDto clubDto, Authentication authentication) {
        String adminUsername = authentication.getName();
        ClubDto createdClub = clubService.createClub(clubDto, adminUsername);
        return new ResponseEntity<>(createdClub, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClubDto> updateClub(@PathVariable Long id, @Valid @RequestBody ClubDto clubDto) {
        ClubDto updatedClub = clubService.updateClub(id, clubDto);
        return ResponseEntity.ok(updatedClub);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteClub(@PathVariable Long id) {
        clubService.deleteClub(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/join")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> joinClub(@PathVariable Long id, Authentication authentication) {
        String studentUsername = authentication.getName();
        clubService.joinClub(id, studentUsername);
        return ResponseEntity.ok("Successfully joined the club");
    }

    @PostMapping("/{id}/leave")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> leaveClub(@PathVariable Long id, Authentication authentication) {
        String studentUsername = authentication.getName();
        clubService.leaveClub(id, studentUsername);
        return ResponseEntity.ok("Successfully left the club");
    }
}
