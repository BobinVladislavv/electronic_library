package com.library.elibrary.repository.spec;

import com.library.elibrary.dto.EditionFilter;
import com.library.elibrary.entity.Edition;
import org.springframework.data.jpa.domain.Specification;

public class EditionSpecifications {

    private EditionSpecifications() {}

    public static Specification<Edition> build(EditionFilter f){
        Specification<Edition> spec = ((root, query, criteriaBuilder) -> criteriaBuilder.conjunction());

        if(f.search()!=null && !f.search().isBlank())
            spec = spec.and(searchByText(f.search()));
        if(f.genreId()!=null)
            spec = spec.and(hasGenre(f.genreId()));
        if(f.yearFrom()!=null)
            spec = spec.and(yearFrom(f.yearFrom()));
        if (f.yearTo()!=null)
            spec = spec.and(yearTo(f.yearTo()));
        if (f.minRating()!=null)
            spec = spec.and(minRating(f.minRating()));

        return spec;
    }

    public static Specification<Edition> searchByText(String search){
        String pattern = "%"+search.toLowerCase()+"%";
        return (root, query, criteriaBuilder) -> {
            var work = root.join("work");
            var author = work.join("author");
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(work.get("title")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(author.get("lastName")), pattern)
            );
        };
    }

    public static Specification<Edition> hasGenre(Long genreId){
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("work").get("genre").get("id"), genreId));
    }

    public static Specification<Edition> yearFrom(Integer from){
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(root.get("publishYear"),from));
    }

    public static Specification<Edition> yearTo(Integer to){
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(root.get("publishYear"), to));
    }

    public static Specification<Edition> minRating(Double min){
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(root.get("averageRating"), min));
    }
}
