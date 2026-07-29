package com.campusconnecthub.repository;

import com.campusconnecthub.entity.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long>, JpaSpecificationExecutor<Announcement> {
    Page<Announcement> findByTitleContainingIgnoreCaseOrMessageContainingIgnoreCase(String title, String message, Pageable pageable);
}
