package com.campusconnecthub.service;

import com.campusconnecthub.dto.ClubDto;
import com.campusconnecthub.dto.UserDto;
import org.springframework.data.domain.Page;

public interface ClubService {
    Page<ClubDto> getAllClubs(String search, String category, String department, int page, int size,
            String currentUsername);

    default Page<ClubDto> getAllClubs(String search, String category, int page, int size, String currentUsername) {
        return getAllClubs(search, category, null, page, size, currentUsername);
    }

    default Page<ClubDto> getAllClubs(String search, int page, int size, String currentUsername) {
        return getAllClubs(search, null, null, page, size, currentUsername);
    }

    ClubDto getClubById(Long id, String currentUsername);

    ClubDto createClub(ClubDto clubDto, String adminUsername);

    ClubDto updateClub(Long id, ClubDto clubDto);

    ClubDto updateClub(Long id, ClubDto clubDto, String adminUsername);

    void deleteClub(Long id);

    void deleteClub(Long id, String adminUsername);

    void joinClub(Long clubId, String studentUsername);

    void leaveClub(Long clubId, String studentUsername);

    Page<UserDto> getClubMembers(Long clubId, int page, int size);
}
