package com.campusconnecthub.service.impl;

import com.campusconnecthub.dto.ClubDto;
import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.entity.Club;
import com.campusconnecthub.entity.ClubMember;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.BadRequestException;
import com.campusconnecthub.exception.DuplicateRegistrationException;
import com.campusconnecthub.exception.ForbiddenException;
import com.campusconnecthub.exception.ResourceNotFoundException;
import com.campusconnecthub.repository.ClubMemberRepository;
import com.campusconnecthub.repository.ClubRepository;
import com.campusconnecthub.repository.UserRepository;
import com.campusconnecthub.service.ClubService;
import com.campusconnecthub.specification.ClubSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClubServiceImpl implements ClubService {

    private final ClubRepository clubRepository;
    private final UserRepository userRepository;
    private final ClubMemberRepository clubMemberRepository;

    public ClubServiceImpl(ClubRepository clubRepository,
                           UserRepository userRepository,
                           ClubMemberRepository clubMemberRepository) {
        this.clubRepository = clubRepository;
        this.userRepository = userRepository;
        this.clubMemberRepository = clubMemberRepository;
    }

    @Override
    public Page<ClubDto> getAllClubs(String search, String category, String department, int page, int size, String currentUsername) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("clubName").ascending());

        User currentUser = null;
        if (currentUsername != null && !currentUsername.equals("anonymousUser")) {
            currentUser = userRepository.findByEmail(currentUsername).orElse(null);
        }

        if (currentUser != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            department = currentUser.getDepartment();
        }

        Page<Club> clubPage = clubRepository.findAll(
                ClubSpecification.filterClubs(search, category, department),
                pageable
        );

        final User userRef = currentUser;
        return clubPage.map(club -> mapToDto(club, userRef));
    }

    @Override
    public ClubDto getClubById(Long id, String currentUsername) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Club not found with id: " + id));

        User user = null;
        if (currentUsername != null && !currentUsername.equals("anonymousUser")) {
            user = userRepository.findByEmail(currentUsername).orElse(null);
        }

        if (user != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(user.getRole())) {
            if (club.getDepartment() != null && !club.getDepartment().equalsIgnoreCase(user.getDepartment())) {
                throw new ForbiddenException("Access denied: Club belongs to another department.");
            }
        }
        return mapToDto(club, user);
    }

    @Override
    @Transactional
    public ClubDto createClub(ClubDto clubDto, String adminUsername) {
        if (clubRepository.existsByClubName(clubDto.getClubName())) {
            throw new BadRequestException("Club with name '" + clubDto.getClubName() + "' already exists");
        }

        User creator = userRepository.findByEmail(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUsername));

        String department = clubDto.getDepartment();
        if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(creator.getRole())) {
            department = creator.getDepartment();
        } else if (department == null || department.trim().isEmpty()) {
            department = creator.getDepartment() != null ? creator.getDepartment() : "General";
        }

        Club club = Club.builder()
                .clubName(clubDto.getClubName())
                .description(clubDto.getDescription())
                .category(clubDto.getCategory() != null ? clubDto.getCategory() : "General")
                .department(department)
                .createdBy(creator)
                .build();

        Club savedClub = clubRepository.save(club);
        return mapToDto(savedClub, creator);
    }

    @Override
    @Transactional
    public ClubDto updateClub(Long id, ClubDto clubDto) {
        return updateClub(id, clubDto, null);
    }

    @Override
    @Transactional
    public ClubDto updateClub(Long id, ClubDto clubDto, String adminUsername) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Club not found with id: " + id));

        if (adminUsername != null) {
            User admin = userRepository.findByEmail(adminUsername).orElse(null);
            if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
                if (club.getDepartment() != null && !club.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                    throw new ForbiddenException("Access denied: Cannot update club belonging to another department.");
                }
            }
        }

        if (!club.getClubName().equalsIgnoreCase(clubDto.getClubName()) &&
                clubRepository.existsByClubName(clubDto.getClubName())) {
            throw new BadRequestException("Club with name '" + clubDto.getClubName() + "' already exists");
        }

        club.setClubName(clubDto.getClubName());
        club.setDescription(clubDto.getDescription());
        if (clubDto.getCategory() != null) {
            club.setCategory(clubDto.getCategory());
        }
        if (clubDto.getDepartment() != null && !clubDto.getDepartment().trim().isEmpty()) {
            club.setDepartment(clubDto.getDepartment());
        }

        Club updatedClub = clubRepository.save(club);
        return mapToDto(updatedClub, null);
    }

    @Override
    @Transactional
    public void deleteClub(Long id) {
        deleteClub(id, null);
    }

    @Override
    @Transactional
    public void deleteClub(Long id, String adminUsername) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Club not found with id: " + id));

        if (adminUsername != null) {
            User admin = userRepository.findByEmail(adminUsername).orElse(null);
            if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
                if (club.getDepartment() != null && !club.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                    throw new ForbiddenException("Access denied: Cannot delete club belonging to another department.");
                }
            }
        }

        clubRepository.delete(club);
    }

    @Override
    @Transactional
    public void joinClub(Long clubId, String studentUsername) {
        User user = userRepository.findByEmail(studentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentUsername));

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Club not found with id: " + clubId));

        if (clubMemberRepository.existsByUserIdAndClubId(user.getId(), club.getId())) {
            throw new DuplicateRegistrationException("You are already a member of this club.");
        }

        ClubMember membership = ClubMember.builder()
                .user(user)
                .club(club)
                .build();

        clubMemberRepository.save(membership);
    }

    @Override
    @Transactional
    public void leaveClub(Long clubId, String studentUsername) {
        User user = userRepository.findByEmail(studentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentUsername));

        ClubMember membership = clubMemberRepository.findByUserIdAndClubId(user.getId(), clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found for club: " + clubId));

        clubMemberRepository.delete(membership);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> getClubMembers(Long clubId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("joinedAt").descending());
        return clubMemberRepository.findByClubId(clubId, pageable)
                .map(m -> UserDto.builder()
                        .id(m.getUser().getId())
                        .name(m.getUser().getName())
                        .email(m.getUser().getEmail())
                        .role(m.getUser().getRole())
                        .department(m.getUser().getDepartment())
                        .enabled(m.getUser().getEnabled())
                        .createdAt(m.getUser().getCreatedAt())
                        .build());
    }

    private ClubDto mapToDto(Club club, User currentUser) {
        boolean isJoined = false;
        if (currentUser != null) {
            isJoined = clubMemberRepository.existsByUserIdAndClubId(currentUser.getId(), club.getId());
        }

        long count = clubMemberRepository.countByClubId(club.getId());

        return ClubDto.builder()
                .id(club.getId())
                .clubName(club.getClubName())
                .description(club.getDescription())
                .category(club.getCategory() != null ? club.getCategory() : "General")
                .department(club.getDepartment())
                .createdById(club.getCreatedBy() != null ? club.getCreatedBy().getId() : null)
                .memberCount(count)
                .isJoined(isJoined)
                .createdAt(club.getCreatedAt())
                .build();
    }
}
