package com.campusconnecthub.service.impl;

import com.campusconnecthub.dto.AnnouncementDto;
import com.campusconnecthub.entity.Announcement;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.ForbiddenException;
import com.campusconnecthub.exception.ResourceNotFoundException;
import com.campusconnecthub.repository.AnnouncementRepository;
import com.campusconnecthub.repository.UserRepository;
import com.campusconnecthub.service.AnnouncementService;
import com.campusconnecthub.specification.AnnouncementSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;

    public AnnouncementServiceImpl(AnnouncementRepository announcementRepository, UserRepository userRepository) {
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Page<AnnouncementDto> getAllAnnouncements(String search, String category, String department, int page, int size, String currentUsername) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        User currentUser = null;
        if (currentUsername != null && !currentUsername.equals("anonymousUser")) {
            currentUser = userRepository.findByEmail(currentUsername).orElse(null);
        }

        if (currentUser != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            department = currentUser.getDepartment();
        }

        Page<Announcement> announcementPage = announcementRepository.findAll(
                AnnouncementSpecification.filterAnnouncements(search, category, department),
                pageable
        );

        return announcementPage.map(this::mapToDto);
    }

    @Override
    public AnnouncementDto getAnnouncementById(Long id) {
        return getAnnouncementById(id, null);
    }

    @Override
    public AnnouncementDto getAnnouncementById(Long id, String currentUsername) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));

        if (currentUsername != null) {
            User user = userRepository.findByEmail(currentUsername).orElse(null);
            if (user != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(user.getRole())) {
                if (announcement.getDepartment() != null && !announcement.getDepartment().equalsIgnoreCase(user.getDepartment())) {
                    throw new ForbiddenException("Access denied: Announcement belongs to another department.");
                }
            }
        }
        return mapToDto(announcement);
    }

    @Override
    @Transactional
    public AnnouncementDto createAnnouncement(AnnouncementDto announcementDto, String adminUsername) {
        User creator = userRepository.findByEmail(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUsername));

        String department = announcementDto.getDepartment();
        if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(creator.getRole())) {
            department = creator.getDepartment();
        } else if (department == null || department.trim().isEmpty()) {
            department = creator.getDepartment() != null ? creator.getDepartment() : "General";
        }

        Announcement announcement = Announcement.builder()
                .title(announcementDto.getTitle())
                .message(announcementDto.getMessage())
                .category(announcementDto.getCategory() != null ? announcementDto.getCategory() : "Circular")
                .department(department)
                .createdBy(creator)
                .build();

        Announcement savedAnnouncement = announcementRepository.save(announcement);
        return mapToDto(savedAnnouncement);
    }

    @Override
    @Transactional
    public AnnouncementDto updateAnnouncement(Long id, AnnouncementDto announcementDto) {
        return updateAnnouncement(id, announcementDto, null);
    }

    @Override
    @Transactional
    public AnnouncementDto updateAnnouncement(Long id, AnnouncementDto announcementDto, String adminUsername) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));

        if (adminUsername != null) {
            User admin = userRepository.findByEmail(adminUsername).orElse(null);
            if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
                if (announcement.getDepartment() != null && !announcement.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                    throw new ForbiddenException("Access denied: Cannot update announcement belonging to another department.");
                }
            }
        }

        announcement.setTitle(announcementDto.getTitle());
        announcement.setMessage(announcementDto.getMessage());
        if (announcementDto.getCategory() != null) {
            announcement.setCategory(announcementDto.getCategory());
        }
        if (announcementDto.getDepartment() != null && !announcementDto.getDepartment().trim().isEmpty()) {
            announcement.setDepartment(announcementDto.getDepartment());
        }

        Announcement updatedAnnouncement = announcementRepository.save(announcement);
        return mapToDto(updatedAnnouncement);
    }

    @Override
    @Transactional
    public void deleteAnnouncement(Long id) {
        deleteAnnouncement(id, null);
    }

    @Override
    @Transactional
    public void deleteAnnouncement(Long id, String adminUsername) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));

        if (adminUsername != null) {
            User admin = userRepository.findByEmail(adminUsername).orElse(null);
            if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
                if (announcement.getDepartment() != null && !announcement.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                    throw new ForbiddenException("Access denied: Cannot delete announcement belonging to another department.");
                }
            }
        }
        announcementRepository.delete(announcement);
    }

    private AnnouncementDto mapToDto(Announcement announcement) {
        return AnnouncementDto.builder()
                .id(announcement.getId())
                .title(announcement.getTitle())
                .message(announcement.getMessage())
                .category(announcement.getCategory())
                .department(announcement.getDepartment())
                .createdById(announcement.getCreatedBy() != null ? announcement.getCreatedBy().getId() : null)
                .createdByName(announcement.getCreatedBy() != null ? announcement.getCreatedBy().getName() : "System")
                .createdAt(announcement.getCreatedAt())
                .build();
    }
}
