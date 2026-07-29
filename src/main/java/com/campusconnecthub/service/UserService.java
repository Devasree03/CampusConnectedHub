package com.campusconnecthub.service;

import com.campusconnecthub.dto.DashboardStatsDto;
import com.campusconnecthub.dto.DepartmentAdminDto;
import com.campusconnecthub.dto.UserDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface UserService {
    UserDto getUserProfile(String email);
    UserDto updateUserProfile(String email, UserDto userDto);
    DashboardStatsDto getDashboardStats(String email);
    Page<UserDto> getAllUsers(int page, int size);
    void deleteUser(Long id);

    UserDto getUserById(Long id);
    UserDto updateUserRole(Long id, String role);
    UserDto updateUserStatus(Long id, boolean enabled);
    
    Page<UserDto> searchAndFilterUsers(String search, String role, Boolean enabled, String departmentFilter, int page, int size);
    default Page<UserDto> searchAndFilterUsers(String search, String role, Boolean enabled, int page, int size) {
        return searchAndFilterUsers(search, role, enabled, null, page, size);
    }

    DashboardStatsDto getAdminDashboardStats();
    List<UserDto> getRecentUsers();

    // Department Admin Management
    Page<DepartmentAdminDto> getDepartmentAdmins(String search, String department, int page, int size);
    DepartmentAdminDto getDepartmentAdminById(Long id);
    DepartmentAdminDto createDepartmentAdmin(DepartmentAdminDto dto);
    DepartmentAdminDto updateDepartmentAdmin(Long id, DepartmentAdminDto dto);
    void deleteDepartmentAdmin(Long id);

    Page<UserDto> getUsersEligibleForPromotion(String search, int page, int size);
    DepartmentAdminDto promoteUserToDepartmentAdmin(Long userId, String department);
    UserDto demoteDepartmentAdminToStudent(Long id);
}
