package com.campusconnecthub.service;

import com.campusconnecthub.dto.AnnouncementDto;
import org.springframework.data.domain.Page;

public interface AnnouncementService {
    Page<AnnouncementDto> getAllAnnouncements(String search, String category, String department, int page, int size, String currentUsername);

    default Page<AnnouncementDto> getAllAnnouncements(String search, int page, int size) {
        return getAllAnnouncements(search, null, null, page, size, null);
    }

    AnnouncementDto getAnnouncementById(Long id);
    AnnouncementDto getAnnouncementById(Long id, String currentUsername);
    AnnouncementDto createAnnouncement(AnnouncementDto announcementDto, String adminUsername);
    AnnouncementDto updateAnnouncement(Long id, AnnouncementDto announcementDto);
    AnnouncementDto updateAnnouncement(Long id, AnnouncementDto announcementDto, String adminUsername);
    void deleteAnnouncement(Long id);
    void deleteAnnouncement(Long id, String adminUsername);
}
