package com.campusconnecthub.repository;

import com.campusconnecthub.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(String role);
    List<User> findTop5ByOrderByCreatedAtDesc();
    List<User> findByDepartment(String department);
    List<User> findByYear(String year);

    @Query("SELECT u FROM User u WHERE " +
            "(:search IS NULL OR :search = '' OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:role IS NULL OR :role = '' OR u.role = :role) AND " +
            "(:department IS NULL OR :department = '' OR :department = 'All' OR LOWER(u.department) = LOWER(:department)) AND " +
            "(:enabled IS NULL OR u.enabled = :enabled)")
    Page<User> searchAndFilterUsers(
            @Param("search") String search,
            @Param("role") String role,
            @Param("enabled") Boolean enabled,
            @Param("department") String department,
            Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
           "u.role NOT IN ('ROLE_SUPER_ADMIN', 'ROLE_ADMIN', 'ROLE_DEPARTMENT_ADMIN') AND " +
           "(:search IS NULL OR :search = '' OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> findUsersEligibleForPromotion(@Param("search") String search, Pageable pageable);
}
