package com.campusconnecthub.service.impl;

import com.campusconnecthub.constant.DepartmentConstants;
import com.campusconnecthub.dto.DashboardStatsDto;
import com.campusconnecthub.dto.DepartmentAdminDto;
import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.BadRequestException;
import com.campusconnecthub.exception.ResourceNotFoundException;
import com.campusconnecthub.repository.*;
import com.campusconnecthub.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ClubRepository clubRepository;
    private final AnnouncementRepository announcementRepository;
    private final OpportunityRepository opportunityRepository;
    private final EventRegistrationRepository eventRegistrationRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           EventRepository eventRepository,
                           ClubRepository clubRepository,
                           AnnouncementRepository announcementRepository,
                           OpportunityRepository opportunityRepository,
                           EventRegistrationRepository eventRegistrationRepository,
                           ClubMemberRepository clubMemberRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.clubRepository = clubRepository;
        this.announcementRepository = announcementRepository;
        this.opportunityRepository = opportunityRepository;
        this.eventRegistrationRepository = eventRegistrationRepository;
        this.clubMemberRepository = clubMemberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDto getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return mapToDto(user);
    }

    @Override
    @Transactional
    public UserDto updateUserProfile(String email, UserDto userDto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        user.setName(userDto.getName());
        user.setDepartment(userDto.getDepartment());
        user.setYear(userDto.getYear());

        User updatedUser = userRepository.save(user);
        return mapToDto(updatedUser);
    }

    @Override
    public DashboardStatsDto getDashboardStats(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        long totalEvents = eventRepository.count();
        long totalClubs = clubRepository.count();
        long totalAnnouncements = announcementRepository.count();
        long totalOpportunities = opportunityRepository.count();
        long totalUsers = userRepository.count();

        long registeredEvents = 0;
        long joinedClubs = 0;

        if ("ROLE_STUDENT".equals(user.getRole())) {
            registeredEvents = eventRegistrationRepository.countByUserId(user.getId());
            joinedClubs = clubMemberRepository.countByUserId(user.getId());
        }

        return DashboardStatsDto.builder()
                .totalEvents(totalEvents)
                .totalClubs(totalClubs)
                .totalAnnouncements(totalAnnouncements)
                .totalOpportunities(totalOpportunities)
                .totalUsers(totalUsers)
                .registeredEventsCount(registeredEvents)
                .joinedClubsCount(joinedClubs)
                .build();
    }

    @Override
    public Page<UserDto> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return userRepository.findAll(pageable).map(this::mapToDto);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToDto(user);
    }

    @Override
    @Transactional
    public UserDto updateUserRole(Long id, String role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        if (!"ROLE_ADMIN".equals(role) && !"ROLE_SUPER_ADMIN".equals(role) && !"ROLE_DEPARTMENT_ADMIN".equals(role) && !"ROLE_STUDENT".equals(role)) {
            throw new BadRequestException("Invalid user role");
        }
        user.setRole(role);
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    @Override
    @Transactional
    public UserDto updateUserStatus(Long id, boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setEnabled(enabled);
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    @Override
    public Page<UserDto> searchAndFilterUsers(String search, String role, Boolean enabled, String departmentFilter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return userRepository.searchAndFilterUsers(search, role, enabled, departmentFilter, pageable).map(this::mapToDto);
    }

    @Override
    public DashboardStatsDto getAdminDashboardStats() {
        long totalEvents = eventRepository.count();
        long totalClubs = clubRepository.count();
        long totalAnnouncements = announcementRepository.count();
        long totalOpportunities = opportunityRepository.count();
        long totalUsers = userRepository.count();
        long totalEventRegistrations = eventRegistrationRepository.count();
        long totalClubMembers = clubMemberRepository.count();

        return DashboardStatsDto.builder()
                .totalEvents(totalEvents)
                .totalClubs(totalClubs)
                .totalAnnouncements(totalAnnouncements)
                .totalOpportunities(totalOpportunities)
                .totalUsers(totalUsers)
                .totalEventRegistrations(totalEventRegistrations)
                .totalClubMembers(totalClubMembers)
                .build();
    }

    @Override
    public List<UserDto> getRecentUsers() {
        return userRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // ==========================================
    // DEPARTMENT ADMIN MANAGEMENT
    // ==========================================
    @Override
    public Page<DepartmentAdminDto> getDepartmentAdmins(String search, String department, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<User> users = userRepository.searchAndFilterUsers(search, "ROLE_DEPARTMENT_ADMIN", null, department, pageable);
        return users.map(this::mapToDeptAdminDto);
    }

    @Override
    public DepartmentAdminDto getDepartmentAdminById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department Admin not found with id: " + id));
        if (!"ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BadRequestException("User is not a Department Admin");
        }
        return mapToDeptAdminDto(user);
    }

    @Override
    @Transactional
    public DepartmentAdminDto createDepartmentAdmin(DepartmentAdminDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email address is already in use: " + dto.getEmail());
        }
        if (dto.getDepartment() == null || dto.getDepartment().trim().isEmpty()) {
            throw new BadRequestException("Department is required for Department Admin");
        }
        if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            throw new BadRequestException("Password is required for new Department Admin");
        }

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role("ROLE_DEPARTMENT_ADMIN")
                .department(dto.getDepartment().trim())
                .enabled(dto.getEnabled() != null ? dto.getEnabled() : true)
                .build();

        User saved = userRepository.save(user);
        return mapToDeptAdminDto(saved);
    }

    @Override
    @Transactional
    public DepartmentAdminDto updateDepartmentAdmin(Long id, DepartmentAdminDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department Admin not found with id: " + id));

        if (!user.getEmail().equalsIgnoreCase(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email address is already in use: " + dto.getEmail());
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail().trim().toLowerCase());
        if (dto.getDepartment() != null && !dto.getDepartment().trim().isEmpty()) {
            user.setDepartment(dto.getDepartment().trim());
        }
        if (dto.getEnabled() != null) {
            user.setEnabled(dto.getEnabled());
        }
        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        User saved = userRepository.save(user);
        return mapToDeptAdminDto(saved);
    }

    @Override
    @Transactional
    public void deleteDepartmentAdmin(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department Admin not found with id: " + id));
        if (!"ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BadRequestException("Target user is not a Department Admin");
        }
        userRepository.delete(user);
    }

    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .department(user.getDepartment())
                .year(user.getYear())
                .enabled(user.getEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private DepartmentAdminDto mapToDeptAdminDto(User user) {
        return DepartmentAdminDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .department(user.getDepartment())
                .role(user.getRole())
                .enabled(user.getEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }

    @Override
    public Page<UserDto> getUsersEligibleForPromotion(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<User> users = userRepository.findUsersEligibleForPromotion(search, pageable);
        return users.map(this::mapToDto);
    }

    @Override
    @Transactional
    public DepartmentAdminDto promoteUserToDepartmentAdmin(Long userId, String department) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if ("ROLE_SUPER_ADMIN".equalsIgnoreCase(user.getRole()) || "ROLE_ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BadRequestException("Cannot promote a Super Admin or system Administrator.");
        }
        if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BadRequestException("User is already a Department Administrator.");
        }

        if (department == null || !DepartmentConstants.SUPPORTED_DEPARTMENTS.contains(department.trim().toUpperCase())) {
            throw new BadRequestException("Invalid department. Supported departments: " + DepartmentConstants.SUPPORTED_DEPARTMENTS);
        }

        user.setRole("ROLE_DEPARTMENT_ADMIN");
        user.setDepartment(department.trim().toUpperCase());

        User saved = userRepository.save(user);
        return mapToDeptAdminDto(saved);
    }

    @Override
    @Transactional
    public UserDto demoteDepartmentAdminToStudent(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department Admin not found with id: " + id));

        if (!"ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BadRequestException("Target user is not a Department Administrator.");
        }

        user.setRole("ROLE_STUDENT");
        user.setDepartment(null); // Remove department assignment

        User saved = userRepository.save(user);
        return mapToDto(saved);
    }
}
