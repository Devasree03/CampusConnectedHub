package com.campusconnecthub.specification;

import com.campusconnecthub.entity.Opportunity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class OpportunitySpecification {

    public static Specification<Opportunity> filterOpportunities(String search, String category, String companyName, String department) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Real-time & button search across Company Name, Title, Description, Category (case-insensitive)
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), pattern);
                Predicate companyLike = cb.like(cb.lower(root.get("companyName")), pattern);
                Predicate catLike = cb.like(cb.lower(root.get("category")), pattern);
                predicates.add(cb.or(titleLike, descLike, companyLike, catLike));
            }

            // Type / Category filter (Internship, Placement, Hackathon, Competition, Full-Time)
            if (StringUtils.hasText(category) && !"all".equalsIgnoreCase(category)) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }

            // Company Name filter
            if (StringUtils.hasText(companyName) && !"all".equalsIgnoreCase(companyName)) {
                String companyPattern = "%" + companyName.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("companyName")), companyPattern));
            }

            // Department filter
            if (StringUtils.hasText(department) && !"all".equalsIgnoreCase(department)) {
                predicates.add(cb.equal(cb.lower(root.get("department")), department.trim().toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Opportunity> filterOpportunities(String search, String category, String companyName) {
        return filterOpportunities(search, category, companyName, null);
    }
}
