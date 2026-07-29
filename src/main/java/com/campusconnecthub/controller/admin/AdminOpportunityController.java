package com.campusconnecthub.controller.admin;

import com.campusconnecthub.dto.OpportunityDto;
import com.campusconnecthub.service.OpportunityService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/opportunities")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'DEPARTMENT_ADMIN')")
public class AdminOpportunityController {

    private final OpportunityService opportunityService;

    public AdminOpportunityController(OpportunityService opportunityService) {
        this.opportunityService = opportunityService;
    }

    @GetMapping
    public ResponseEntity<Page<OpportunityDto>> getAllOpportunities(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "companyName", required = false) String companyName,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        String cat = (category == null || category.trim().isEmpty() || "All".equalsIgnoreCase(category)) ? null : category;
        Page<OpportunityDto> opportunities = opportunityService.getAllOpportunities(cat, search, companyName, department, page, size, adminUsername);
        return ResponseEntity.ok(opportunities);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OpportunityDto> getOpportunityById(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        OpportunityDto opportunity = opportunityService.getOpportunityById(id, adminUsername);
        return ResponseEntity.ok(opportunity);
    }

    @PostMapping
    public ResponseEntity<OpportunityDto> createOpportunity(@Valid @RequestBody OpportunityDto opportunityDto, Authentication authentication) {
        String adminUsername = authentication.getName();
        OpportunityDto createdOpportunity = opportunityService.createOpportunity(opportunityDto, adminUsername);
        return new ResponseEntity<>(createdOpportunity, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OpportunityDto> updateOpportunity(@PathVariable Long id, @Valid @RequestBody OpportunityDto opportunityDto, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        OpportunityDto updatedOpportunity = opportunityService.updateOpportunity(id, opportunityDto, adminUsername);
        return ResponseEntity.ok(updatedOpportunity);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOpportunity(@PathVariable Long id, Authentication authentication) {
        String adminUsername = authentication != null ? authentication.getName() : null;
        opportunityService.deleteOpportunity(id, adminUsername);
        return ResponseEntity.noContent().build();
    }
}
