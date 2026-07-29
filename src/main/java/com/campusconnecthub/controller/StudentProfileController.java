package com.campusconnecthub.controller;

import com.campusconnecthub.dto.StudentProfileDto;
import com.campusconnecthub.service.StudentProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student/profile")
public class StudentProfileController {

    private final StudentProfileService studentProfileService;

    public StudentProfileController(StudentProfileService studentProfileService) {
        this.studentProfileService = studentProfileService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<StudentProfileDto> getStudentProfile(Authentication authentication) {
        String email = authentication.getName();
        StudentProfileDto profile = studentProfileService.getProfileByEmail(email);
        return ResponseEntity.ok(profile);
    }

    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<StudentProfileDto> updateStudentProfile(
            @Valid @RequestBody StudentProfileDto profileDto,
            Authentication authentication) {
        String email = authentication.getName();
        StudentProfileDto updatedProfile = studentProfileService.updateProfile(email, profileDto);
        return ResponseEntity.ok(updatedProfile);
    }

    @PostMapping("/photo")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<StudentProfileDto> uploadProfilePhoto(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        String email = authentication.getName();
        StudentProfileDto updatedProfile = studentProfileService.uploadProfilePhoto(email, file);
        return ResponseEntity.ok(updatedProfile);
    }
}
