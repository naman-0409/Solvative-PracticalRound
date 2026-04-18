package com.solvative.bookvault.book;

import org.springframework.data.jpa.domain.Specification;

public final class BookSpecifications {

    private BookSpecifications() {
    }

    public static Specification<Book> withFilters(String genre, String author, Boolean available) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();
            if (genre != null && !genre.isBlank()) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.equal(criteriaBuilder.lower(root.get("genre")), genre.toLowerCase()));
            }
            if (author != null && !author.isBlank()) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("author")), "%" + author.toLowerCase() + "%"));
            }
            if (Boolean.TRUE.equals(available)) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.greaterThan(root.get("availableCopies"), 0));
            }
            return predicates;
        };
    }
}
