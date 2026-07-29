package com.campusconnecthub.controller.admin;

import com.campusconnecthub.dto.ClubDto;
import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.service.ClubService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/clubs")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'DEPARTMENT_ADMIN')")
public class AdminClubController {

    private final ClubService clubService;

    public AdminClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    @GetMapping
    public ResponseEntity<Page<ClubDto>> getAllClubs(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        Page<ClubDto> clubs = clubService.getAllClubs(search, category, department, page, size, adminUsername);
        return ResponseEntity.ok(clubs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubDto> getClubById(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        ClubDto club = clubService.getClubById(id, adminUsername);
        return ResponseEntity.ok(club);
    }

    @PostMapping
    public ResponseEntity<ClubDto> createClub(@Valid @RequestBody ClubDto clubDto, Authentication authentication) {
        String adminUsername = authentication.getName();
        ClubDto createdClub = clubService.createClub(clubDto, adminUsername);
        return new ResponseEntity<>(createdClub, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClubDto> updateClub(@PathVariable Long id, @Valid @RequestBody ClubDto clubDto, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        ClubDto updatedClub = clubService.updateClub(id, clubDto, adminUsername);
        return ResponseEntity.ok(updatedClub);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClub(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        clubService.deleteClub(id, adminUsername);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<Page<UserDto>> getClubMembers(
            @PathVariable Long id,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Page<UserDto> members = clubService.getClubMembers(id, page, size);
        return ResponseEntity.ok(members);
    }
}
