package com.campusconnecthub.service.impl;

import com.campusconnecthub.dto.OpportunityDto;
import com.campusconnecthub.entity.Opportunity;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.ForbiddenException;
import com.campusconnecthub.exception.ResourceNotFoundException;
import com.campusconnecthub.repository.OpportunityRepository;
import com.campusconnecthub.repository.UserRepository;
import com.campusconnecthub.service.OpportunityService;
import com.campusconnecthub.specification.OpportunitySpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpportunityServiceImpl implements OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;

    public OpportunityServiceImpl(OpportunityRepository opportunityRepository, UserRepository userRepository) {
        this.opportunityRepository = opportunityRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Page<OpportunityDto> getAllOpportunities(String category, String search, String companyName, String department, int page, int size, String currentUsername) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("deadline").ascending());

        User currentUser = null;
        if (currentUsername != null && !currentUsername.equals("anonymousUser")) {
            currentUser = userRepository.findByEmail(currentUsername).orElse(null);
        }

        if (currentUser != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            department = currentUser.getDepartment();
        }

        Page<Opportunity> opportunityPage = opportunityRepository.findAll(
                OpportunitySpecification.filterOpportunities(search, category, companyName, department),
                pageable
        );
        return opportunityPage.map(this::mapToDto);
    }

    @Override
    public OpportunityDto getOpportunityById(Long id) {
        return getOpportunityById(id, null);
    }

    @Override
    public OpportunityDto getOpportunityById(Long id, String currentUsername) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));

        if (currentUsername != null) {
            User user = userRepository.findByEmail(currentUsername).orElse(null);
            if (user != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(user.getRole())) {
                if (opportunity.getDepartment() != null && !opportunity.getDepartment().equalsIgnoreCase(user.getDepartment())) {
                    throw new ForbiddenException("Access denied: Opportunity belongs to another department.");
                }
            }
        }
        return mapToDto(opportunity);
    }

    @Override
    @Transactional
    public OpportunityDto createOpportunity(OpportunityDto opportunityDto, String adminUsername) {
        User creator = userRepository.findByEmail(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUsername));

        String department = opportunityDto.getDepartment();
        if ("ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(creator.getRole())) {
            department = creator.getDepartment();
        } else if (department == null || department.trim().isEmpty()) {
            department = creator.getDepartment() != null ? creator.getDepartment() : "General";
        }

        Opportunity opportunity = Opportunity.builder()
                .title(opportunityDto.getTitle())
                .companyName(opportunityDto.getCompanyName() != null ? opportunityDto.getCompanyName() : "Campus Drive")
                .description(opportunityDto.getDescription())
                .deadline(opportunityDto.getDeadline())
                .category(opportunityDto.getCategory())
                .department(department)
                .createdBy(creator)
                .build();

        Opportunity savedOpportunity = opportunityRepository.save(opportunity);
        return mapToDto(savedOpportunity);
    }

    @Override
    @Transactional
    public OpportunityDto updateOpportunity(Long id, OpportunityDto opportunityDto) {
        return updateOpportunity(id, opportunityDto, null);
    }

    @Override
    @Transactional
    public OpportunityDto updateOpportunity(Long id, OpportunityDto opportunityDto, String adminUsername) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));

        if (adminUsername != null) {
            User admin = userRepository.findByEmail(adminUsername).orElse(null);
            if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
                if (opportunity.getDepartment() != null && !opportunity.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                    throw new ForbiddenException("Access denied: Cannot update opportunity belonging to another department.");
                }
            }
        }

        opportunity.setTitle(opportunityDto.getTitle());
        if (opportunityDto.getCompanyName() != null) {
            opportunity.setCompanyName(opportunityDto.getCompanyName());
        }
        opportunity.setDescription(opportunityDto.getDescription());
        opportunity.setDeadline(opportunityDto.getDeadline());
        opportunity.setCategory(opportunityDto.getCategory());
        if (opportunityDto.getDepartment() != null && !opportunityDto.getDepartment().trim().isEmpty()) {
            opportunity.setDepartment(opportunityDto.getDepartment());
        }

        Opportunity updatedOpportunity = opportunityRepository.save(opportunity);
        return mapToDto(updatedOpportunity);
    }

    @Override
    @Transactional
    public void deleteOpportunity(Long id) {
        deleteOpportunity(id, null);
    }

    @Override
    @Transactional
    public void deleteOpportunity(Long id, String adminUsername) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));

        if (adminUsername != null) {
            User admin = userRepository.findByEmail(adminUsername).orElse(null);
            if (admin != null && "ROLE_DEPARTMENT_ADMIN".equalsIgnoreCase(admin.getRole())) {
                if (opportunity.getDepartment() != null && !opportunity.getDepartment().equalsIgnoreCase(admin.getDepartment())) {
                    throw new ForbiddenException("Access denied: Cannot delete opportunity belonging to another department.");
                }
            }
        }
        opportunityRepository.delete(opportunity);
    }

    private OpportunityDto mapToDto(Opportunity opportunity) {
        return OpportunityDto.builder()
                .id(opportunity.getId())
                .title(opportunity.getTitle())
                .companyName(opportunity.getCompanyName() != null ? opportunity.getCompanyName() : "Campus Drive")
                .description(opportunity.getDescription())
                .deadline(opportunity.getDeadline())
                .category(opportunity.getCategory())
                .department(opportunity.getDepartment())
                .createdById(opportunity.getCreatedBy() != null ? opportunity.getCreatedBy().getId() : null)
                .createdAt(opportunity.getCreatedAt())
                .build();
    }
}
