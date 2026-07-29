package com.campusconnecthub.repository;

import com.campusconnecthub.entity.Opportunity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface OpportunityRepository extends JpaRepository<Opportunity, Long>, JpaSpecificationExecutor<Opportunity> {
    Page<Opportunity> findByCategory(String category, Pageable pageable);
    Page<Opportunity> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Opportunity> findByCategoryAndTitleContainingIgnoreCase(String category, String title, Pageable pageable);
}
