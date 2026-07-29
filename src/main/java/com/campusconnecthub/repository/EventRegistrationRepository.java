package com.campusconnecthub.repository;

import com.campusconnecthub.entity.EventRegistration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    long countByEventId(Long eventId);
    long countByEventIdAndStatus(Long eventId, String status);
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    Optional<EventRegistration> findByUserIdAndEventId(Long userId, Long eventId);
    Optional<EventRegistration> findFirstByEventIdAndStatusOrderByRegisteredAtAsc(Long eventId, String status);
    long countByUserId(Long userId);
    List<EventRegistration> findByUserId(Long userId);
    List<EventRegistration> findByEventId(Long eventId);
    List<EventRegistration> findByEventIdAndStatus(Long eventId, String status);
    Page<EventRegistration> findByEventId(Long eventId, Pageable pageable);
    Page<EventRegistration> findByEventIdAndStatus(Long eventId, String status, Pageable pageable);
}
