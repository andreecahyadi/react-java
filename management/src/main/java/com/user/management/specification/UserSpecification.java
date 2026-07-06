package com.user.management.specification;

import com.user.management.entities.User;
import com.user.management.models.UserFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    public static Specification<User> findFilter(UserFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getId() != null) {
                predicates.add(cb.equal(root.get("id"), filter.getId()));
            }

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
            }

            if (filter.getSearch() != null && !filter.getSearch().isBlank()) {
                String rawSearch = filter.getSearch().trim();
                String likeTerm = "%" + rawSearch.toLowerCase() + "%";

                List<Predicate> searchPredicates = new ArrayList<>();

                searchPredicates.add(cb.like(cb.lower(root.get("username")), likeTerm));
                searchPredicates.add(cb.like(cb.lower(root.get("name")), likeTerm));

                if (rawSearch.matches("\\d+")) {
                    searchPredicates.add(cb.equal(root.get("id"), Integer.parseInt(rawSearch)));
                }

                predicates.add(cb.or(searchPredicates.toArray(new Predicate[0])));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
