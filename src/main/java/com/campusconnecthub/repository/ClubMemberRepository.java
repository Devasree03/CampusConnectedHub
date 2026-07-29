package com.campusconnecthub.repository;

import com.campusconnecthub.entity.ClubMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClubMemberRepository extends JpaRepository<ClubMember, Long> {
    long countByClubId(Long clubId);
    boolean existsByUserIdAndClubId(Long userId, Long clubId);
    Optional<ClubMember> findByUserIdAndClubId(Long userId, Long clubId);
    long countByUserId(Long userId);
    List<ClubMember> findByUserId(Long userId);
    List<ClubMember> findByClubId(Long clubId);
    org.springframework.data.domain.Page<ClubMember> findByClubId(Long clubId, org.springframework.data.domain.Pageable pageable);
}
