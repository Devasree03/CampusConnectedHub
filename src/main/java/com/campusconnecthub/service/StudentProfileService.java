package com.campusconnecthub.service;

import com.campusconnecthub.dto.StudentProfileDto;
import com.campusconnecthub.entity.User;
import org.springframework.web.multipart.MultipartFile;

public interface StudentProfileService {
    StudentProfileDto getProfileByEmail(String email);
    StudentProfileDto updateProfile(String email, StudentProfileDto profileDto);
    StudentProfileDto uploadProfilePhoto(String email, MultipartFile file);
    StudentProfileDto createEmptyProfileForUser(User user);
}
