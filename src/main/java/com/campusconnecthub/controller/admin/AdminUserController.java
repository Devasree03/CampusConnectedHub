package com.campusconnecthub.controller.admin;

import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.ForbiddenException;
import com.campusconnecthub.repository.UserRepository;
import com.campusconnecthub.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'DEPARTMENT_ADMIN')")
public class AdminUserController {

    private final UserService userService;
    private final UserRepository userRepository;

    public AdminUserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<Page<UserDto>> getAllUsers(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "department", required = false) String departmentFilter,
            @RequestParam(value = "enabled", required = false) Boolean enabled,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            Authentication authentication) {

        User currentUser = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (currentUser != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            // Department Admin can only view students of their own department
            departmentFilter = currentUser.getDepartment();
            role = "ROLE_STUDENT";
        }

        Page<UserDto> users = userService.searchAndFilterUsers(search, role, enabled, departmentFilter, page, size);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id, Authentication authentication) {
        UserDto user = userService.getUserById(id);
        User currentUser = userRepository.findByEmail(authentication.getName()).orElse(null);

        if (currentUser != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            if (user.getDepartment() == null || !user.getDepartment().equalsIgnoreCase(currentUser.getDepartment())) {
                throw new ForbiddenException("Access denied: You can only view users from your own department.");
            }
        }
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<UserDto> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {
        String role = payload.get("role");
        UserDto updatedUser = userService.updateUserRole(id, role);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<UserDto> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> payload) {
        Boolean enabled = payload.get("enabled");
        if (enabled == null) {
            enabled = true;
        }
        UserDto updatedUser = userService.updateUserStatus(id, enabled);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
