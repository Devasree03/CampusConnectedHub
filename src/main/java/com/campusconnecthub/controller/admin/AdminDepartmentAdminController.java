package com.campusconnecthub.controller.admin;

import com.campusconnecthub.constant.DepartmentConstants;
import com.campusconnecthub.dto.DepartmentAdminDto;
import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/department-admins")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminDepartmentAdminController {

    private final UserService userService;

    public AdminDepartmentAdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Page<DepartmentAdminDto>> getDepartmentAdmins(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Page<DepartmentAdminDto> admins = userService.getDepartmentAdmins(search, department, page, size);
        return ResponseEntity.ok(admins);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentAdminDto> getDepartmentAdminById(@PathVariable Long id) {
        DepartmentAdminDto admin = userService.getDepartmentAdminById(id);
        return ResponseEntity.ok(admin);
    }

    @PostMapping
    public ResponseEntity<DepartmentAdminDto> createDepartmentAdmin(@Valid @RequestBody DepartmentAdminDto dto) {
        DepartmentAdminDto created = userService.createDepartmentAdmin(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepartmentAdminDto> updateDepartmentAdmin(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentAdminDto dto) {
        DepartmentAdminDto updated = userService.updateDepartmentAdmin(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartmentAdmin(@PathVariable Long id) {
        userService.deleteDepartmentAdmin(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/departments")
    public ResponseEntity<List<String>> getSupportedDepartments() {
        return ResponseEntity.ok(DepartmentConstants.SUPPORTED_DEPARTMENTS);
    }

    @GetMapping("/eligible-users")
    public ResponseEntity<Page<UserDto>> getUsersEligibleForPromotion(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Page<UserDto> users = userService.getUsersEligibleForPromotion(search, page, size);
        return ResponseEntity.ok(users);
    }

    @PostMapping("/promote/{userId}")
    public ResponseEntity<DepartmentAdminDto> promoteUserToDepartmentAdmin(
            @PathVariable Long userId,
            @RequestParam("department") String department) {
        DepartmentAdminDto promoted = userService.promoteUserToDepartmentAdmin(userId, department);
        return ResponseEntity.ok(promoted);
    }

    @PostMapping("/demote/{id}")
    public ResponseEntity<UserDto> demoteDepartmentAdminToStudent(@PathVariable Long id) {
        UserDto demoted = userService.demoteDepartmentAdminToStudent(id);
        return ResponseEntity.ok(demoted);
    }
}
