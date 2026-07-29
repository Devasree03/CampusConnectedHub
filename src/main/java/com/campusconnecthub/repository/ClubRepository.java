package com.campusconnecthub.repository;

import com.campusconnecthub.entity.Club;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ClubRepository extends JpaRepository<Club, Long>, JpaSpecificationExecutor<Club> {
    Page<Club> findByClubNameContainingIgnoreCase(String clubName, Pageable pageable);
    boolean existsByClubName(String clubName);
}
