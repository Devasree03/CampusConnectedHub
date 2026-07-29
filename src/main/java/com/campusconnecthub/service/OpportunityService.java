package com.campusconnecthub.service;

import com.campusconnecthub.dto.OpportunityDto;
import org.springframework.data.domain.Page;

public interface OpportunityService {
    Page<OpportunityDto> getAllOpportunities(String category, String search, String companyName, String department, int page, int size, String currentUsername);

    default Page<OpportunityDto> getAllOpportunities(String category, String search, String companyName, int page, int size) {
        return getAllOpportunities(category, search, companyName, null, page, size, null);
    }

    default Page<OpportunityDto> getAllOpportunities(String category, String search, int page, int size) {
        return getAllOpportunities(category, search, null, null, page, size, null);
    }

    OpportunityDto getOpportunityById(Long id);
    OpportunityDto getOpportunityById(Long id, String currentUsername);
    OpportunityDto createOpportunity(OpportunityDto opportunityDto, String adminUsername);
    OpportunityDto updateOpportunity(Long id, OpportunityDto opportunityDto);
    OpportunityDto updateOpportunity(Long id, OpportunityDto opportunityDto, String adminUsername);
    void deleteOpportunity(Long id);
    void deleteOpportunity(Long id, String adminUsername);
}
