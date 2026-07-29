package com.campusconnecthub.service.impl;

import com.campusconnecthub.dto.StudentProfileDto;
import com.campusconnecthub.entity.StudentProfile;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.BadRequestException;
import com.campusconnecthub.exception.ResourceNotFoundException;
import com.campusconnecthub.repository.StudentProfileRepository;
import com.campusconnecthub.repository.UserRepository;
import com.campusconnecthub.service.StudentProfileService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class StudentProfileServiceImpl implements StudentProfileService {

    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png");
    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList("image/jpeg", "image/jpg", "image/png");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10}$");

    public StudentProfileServiceImpl(StudentProfileRepository profileRepository, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Override
    public StudentProfileDto getProfileByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        StudentProfile profile = profileRepository.findByUser(user)
                .orElseGet(() -> createEntityForUser(user));

        return mapToDto(profile);
    }

    @Override
    public StudentProfileDto createEmptyProfileForUser(User user) {
        return profileRepository.findByUser(user)
                .map(this::mapToDto)
                .orElseGet(() -> mapToDto(createEntityForUser(user)));
    }

    private StudentProfile createEntityForUser(User user) {
        StudentProfile profile = StudentProfile.builder()
                .user(user)
                .fullName(user.getName() != null ? user.getName() : "")
                .email(user.getEmail())
                .registerNumber("")
                .department(user.getDepartment() != null ? user.getDepartment() : "")
                .yearOfStudy(user.getYear() != null ? user.getYear() : "")
                .phoneNumber("")
                .profilePhotoPath("")
                .build();

        return profileRepository.save(profile);
    }

    @Override
    public StudentProfileDto updateProfile(String email, StudentProfileDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        StudentProfile profile = profileRepository.findByUser(user)
                .orElseGet(() -> createEntityForUser(user));

        // Validate required fields
        if (!StringUtils.hasText(dto.getFullName())) {
            throw new BadRequestException("Full Name is required");
        }
        if (!StringUtils.hasText(dto.getRegisterNumber())) {
            throw new BadRequestException("Register Number is required");
        }
        if (!StringUtils.hasText(dto.getDepartment())) {
            throw new BadRequestException("Department is required");
        }
        if (!StringUtils.hasText(dto.getYearOfStudy())) {
            throw new BadRequestException("Year of Study is required");
        }

        // Validate Phone Number
        if (StringUtils.hasText(dto.getPhoneNumber())) {
            String trimmedPhone = dto.getPhoneNumber().trim();
            if (!PHONE_PATTERN.matcher(trimmedPhone).matches()) {
                throw new BadRequestException("Phone number must be a valid 10-digit number");
            }
            profile.setPhoneNumber(trimmedPhone);
        } else {
            profile.setPhoneNumber("");
        }

        // Update profile fields
        profile.setFullName(dto.getFullName().trim());
        profile.setRegisterNumber(dto.getRegisterNumber().trim());
        profile.setDepartment(dto.getDepartment().trim());
        profile.setYearOfStudy(dto.getYearOfStudy().trim());

        // Keep email read-only
        profile.setEmail(user.getEmail());

        // Update User basic details to stay in sync
        user.setName(dto.getFullName().trim());
        user.setDepartment(dto.getDepartment().trim());
        user.setYear(dto.getYearOfStudy().trim());
        userRepository.save(user);

        StudentProfile updatedProfile = profileRepository.save(profile);
        return mapToDto(updatedProfile);
    }

    @Override
    public StudentProfileDto uploadProfilePhoto(String email, MultipartFile file) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        StudentProfile profile = profileRepository.findByUser(user)
                .orElseGet(() -> createEntityForUser(user));

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a profile photo file to upload.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Profile photo size exceeds maximum limit of 5MB.");
        }

        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();

        boolean hasValidExtension = originalFilename != null && ALLOWED_EXTENSIONS.stream()
                .anyMatch(ext -> originalFilename.toLowerCase().endsWith(ext));

        boolean hasValidContentType = contentType != null && ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase());

        if (!hasValidExtension || !hasValidContentType) {
            throw new BadRequestException("Only JPG, JPEG, and PNG image files are allowed.");
        }

        try {
            Path uploadDir = Paths.get("uploads", "profile-photos");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            } else {
                extension = ".jpg";
            }

            String filename = "user_" + user.getId() + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
            Path filePath = uploadDir.resolve(filename);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            }

            String photoPath = "/uploads/profile-photos/" + filename;
            profile.setProfilePhotoPath(photoPath);
            StudentProfile updatedProfile = profileRepository.save(profile);

            return mapToDto(updatedProfile);
        } catch (IOException e) {
            throw new BadRequestException("Could not store profile photo file: " + e.getMessage());
        }
    }

    private StudentProfileDto mapToDto(StudentProfile profile) {
        return StudentProfileDto.builder()
                .id(profile.getId())
                .userId(profile.getUser() != null ? profile.getUser().getId() : null)
                .fullName(profile.getFullName())
                .email(profile.getEmail())
                .registerNumber(profile.getRegisterNumber())
                .department(profile.getDepartment())
                .yearOfStudy(profile.getYearOfStudy())
                .phoneNumber(profile.getPhoneNumber())
                .profilePhotoPath(profile.getProfilePhotoPath())
                .build();
    }
}
