package com.campusconnecthub.specification;

import com.campusconnecthub.entity.Club;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class ClubSpecification {

    public static Specification<Club> filterClubs(String search, String category, String department) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Real-time & button search across Club Name, Description, Category (case-insensitive)
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate nameLike = cb.like(cb.lower(root.get("clubName")), pattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), pattern);
                Predicate catLike = cb.like(cb.lower(root.get("category")), pattern);
                predicates.add(cb.or(nameLike, descLike, catLike));
            }

            // Category filter
            if (StringUtils.hasText(category) && !"all".equalsIgnoreCase(category)) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }

            // Department filter
            if (StringUtils.hasText(department) && !"all".equalsIgnoreCase(department)) {
                predicates.add(cb.equal(cb.lower(root.get("department")), department.trim().toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Club> filterClubs(String search, String category) {
        return filterClubs(search, category, null);
    }
}
