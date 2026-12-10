package com.devdelima.cinemaapi.movie.repository;

import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MovieRepository extends JpaRepository<Movie, UUID> {
    Optional<Movie> findByTitle(String title);
    Page<Movie> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Movie> findByGenre(String genre, Pageable pageable);
    Page<Movie> findByAgeRating(AgeRating ageRating, Pageable pageable);
    boolean existsByTitleIgnoreCase(String title);
}
