package com.campusconnecthub.repository;

import com.campusconnecthub.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByEventIdAndUserId(Long eventId, Long userId);
    List<Attendance> findByEventId(Long eventId);
    long countByEventIdAndStatus(Long eventId, String status);
    boolean existsByEventIdAndUserId(Long eventId, Long userId);
}
