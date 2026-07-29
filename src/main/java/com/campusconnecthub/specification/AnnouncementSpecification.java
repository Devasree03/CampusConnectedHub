package com.campusconnecthub.specification;

import com.campusconnecthub.entity.Announcement;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class AnnouncementSpecification {

    public static Specification<Announcement> filterAnnouncements(String search, String category, String department) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("title")), pattern);
                Predicate msgLike = cb.like(cb.lower(root.get("message")), pattern);
                Predicate catLike = cb.like(cb.lower(root.get("category")), pattern);
                predicates.add(cb.or(titleLike, msgLike, catLike));
            }

            if (StringUtils.hasText(category) && !"all".equalsIgnoreCase(category)) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }

            if (StringUtils.hasText(department) && !"all".equalsIgnoreCase(department)) {
                predicates.add(cb.equal(cb.lower(root.get("department")), department.trim().toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Announcement> filterAnnouncements(String search) {
        return filterAnnouncements(search, null, null);
    }
}
