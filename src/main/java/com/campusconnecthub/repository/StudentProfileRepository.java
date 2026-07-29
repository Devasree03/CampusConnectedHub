package com.campusconnecthub.repository;

import com.campusconnecthub.entity.StudentProfile;
import com.campusconnecthub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUser(User user);
    Optional<StudentProfile> findByUserId(Long userId);
    Optional<StudentProfile> findByUserEmail(String email);
    boolean existsByUserId(Long userId);
    boolean existsByUserEmail(String email);
}
