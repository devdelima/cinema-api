package com.devdelima.cinemaapi.movie.service.specification;

import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.model.Movie;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class MovieSpecification {
    private MovieSpecification(){}

    public static Specification<Movie> withFilters(String title, String genre, AgeRating ageRating) {
        return ((root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            // Filter by title
            if(title != null && !title.isBlank()){
                predicates = criteriaBuilder.and(
                        predicates, criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("title")),
                                "%" + title.toLowerCase(Locale.ROOT) + "%"
                        ));
            }

            // Filter by genre
            if(genre != null && !genre.isBlank()){
                predicates = criteriaBuilder.and(
                        predicates, criteriaBuilder.equal(
                                criteriaBuilder.lower(root.get("genre")),
                                genre.toLowerCase(Locale.ROOT)
                        )
                );
            }

            // Filter by Age Rating
            if(ageRating != null){
                predicates = criteriaBuilder.and(
                        predicates, criteriaBuilder.equal(
                                root.get("ageRating"), ageRating
                        )
                );
            }

            return predicates;
        });
    }
}
