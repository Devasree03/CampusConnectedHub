package com.campusconnecthub.specification;

import com.campusconnecthub.entity.Event;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class EventSpecification {

    public static Specification<Event> filterEvents(String search, String category, String status, String dateStr, String department) {
        return filterEvents(search, category, status, null, dateStr, department);
    }

    public static Specification<Event> filterEvents(String search, String category, String status, String approvalStatus, String dateStr, String department) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Real-time & button search across Title, Description, Category, Venue (case-insensitive)
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), pattern);
                Predicate catLike = cb.like(cb.lower(root.get("category")), pattern);
                Predicate venueLike = cb.like(cb.lower(root.get("venue")), pattern);
                predicates.add(cb.or(titleLike, descLike, catLike, venueLike));
            }

            // Category filter
            if (StringUtils.hasText(category) && !"all".equalsIgnoreCase(category)) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }

            // Department filter
            if (StringUtils.hasText(department) && !"all".equalsIgnoreCase(department)) {
                predicates.add(cb.equal(cb.lower(root.get("department")), department.trim().toLowerCase()));
            }

            // Status filter (Upcoming / Ongoing / Completed)
            if (StringUtils.hasText(status) && !"all".equalsIgnoreCase(status)) {
                LocalDateTime now = LocalDateTime.now();
                if ("upcoming".equalsIgnoreCase(status)) {
                    predicates.add(cb.greaterThan(root.get("date"), now));
                } else if ("completed".equalsIgnoreCase(status)) {
                    predicates.add(cb.lessThan(root.get("date"), now));
                } else if ("ongoing".equalsIgnoreCase(status)) {
                    LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
                    LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
                    predicates.add(cb.between(root.get("date"), startOfDay, endOfDay));
                }
            }

            // Approval Status filter
            if (StringUtils.hasText(approvalStatus) && !"all".equalsIgnoreCase(approvalStatus)) {
                predicates.add(cb.equal(cb.lower(root.get("approvalStatus")), approvalStatus.trim().toLowerCase()));
            }

            // Specific Date filter
            if (StringUtils.hasText(dateStr)) {
                try {
                    LocalDate filterDate = LocalDate.parse(dateStr.trim());
                    LocalDateTime startOfDay = filterDate.atStartOfDay();
                    LocalDateTime endOfDay = filterDate.atTime(LocalTime.MAX);
                    predicates.add(cb.between(root.get("date"), startOfDay, endOfDay));
                } catch (Exception ignored) {}
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Event> filterEvents(String search, String category, String status, String dateStr) {
        return filterEvents(search, category, status, null, dateStr, null);
    }
}
