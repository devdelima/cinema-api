package com.devdelima.cinemaapi.movie.repository;

import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.model.Movie;
import com.devdelima.cinemaapi.movie.service.specification.MovieSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("MovieRepository")
class MovieRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private MovieRepository repository;

    @Nested
    @DisplayName("findByTitle")
    class FindByTitle {

        @Test
        @DisplayName("returns the movie when the exact title exists")
        void returnsMovieWhenExactTitleExists() {
            var saved = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            assertThat(repository.findByTitle("Dune"))
                    .hasValueSatisfying(movie -> assertThat(movie.getId()).isEqualTo(saved.getId()));
        }

        @Test
        @DisplayName("returns empty when the title does not exist")
        void returnsEmptyWhenTitleDoesNotExist() {
            assertThat(repository.findByTitle("Dune")).isEmpty();
        }
    }

    @Nested
    @DisplayName("existsByTitleIgnoreCase")
    class ExistsByTitleIgnoreCase {

        @Test
        @DisplayName("returns true when a title exists ignoring case")
        void returnsTrueWhenTitleExistsIgnoringCase() {
            givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            assertThat(repository.existsByTitleIgnoreCase("dune")).isTrue();
        }

        @Test
        @DisplayName("returns false when the title does not exist")
        void returnsFalseWhenTitleDoesNotExist() {
            assertThat(repository.existsByTitleIgnoreCase("Dune")).isFalse();
        }
    }

    @Nested
    @DisplayName("findAll with MovieSpecification")
    class SearchWithSpecification {

        @Test
        @DisplayName("returns only the movies whose title contains the filter, ignoring case")
        void returnsMoviesFilteredByTitle() {
            givenMovies();

            var page = repository.findAll(
                    MovieSpecification.withFilters("dun", null, null), aPage());

            assertThat(page.getTotalElements()).isEqualTo(1);
            assertThat(page.getContent().get(0).getTitle()).isEqualTo("Dune");
        }

        @Test
        @DisplayName("returns only the movies of the genre, ignoring case")
        void returnsMoviesFilteredByGenre() {
            givenMovies();

            var page = repository.findAll(
                    MovieSpecification.withFilters(null, "sci-fi", null), aPage());

            assertThat(page.getTotalElements()).isEqualTo(1);
            assertThat(page.getContent().get(0).getTitle()).isEqualTo("Dune");
        }

        @Test
        @DisplayName("returns only the movies with the age rating")
        void returnsMoviesFilteredByAgeRating() {
            givenMovies();

            var page = repository.findAll(
                    MovieSpecification.withFilters(null, null, AgeRating.PG_13), aPage());

            assertThat(page.getTotalElements()).isEqualTo(2);
        }

        @Test
        @DisplayName("returns only the movies that match all filters combined")
        void returnsMoviesMatchingAllFilters() {
            givenMovies();

            var page = repository.findAll(
                    MovieSpecification.withFilters("inter", "adventure", AgeRating.PG_13), aPage());

            assertThat(page.getTotalElements()).isEqualTo(1);
            assertThat(page.getContent().get(0).getTitle()).isEqualTo("Interstellar");
        }

        @Test
        @DisplayName("returns every movie when there are no filters")
        void returnsEveryMovieWhenNoFilters() {
            givenMovies();

            var page = repository.findAll(
                    MovieSpecification.withFilters(null, null, null), aPage());

            assertThat(page.getTotalElements()).isEqualTo(3);
        }

        @Test
        @DisplayName("returns an empty page when nothing matches")
        void returnsEmptyPageWhenNothingMatches() {
            givenMovies();

            var page = repository.findAll(
                    MovieSpecification.withFilters("zzz", null, null), aPage());

            assertThat(page.getTotalElements()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("title uniqueness")
    class UniqueTitle {

        @Test
        @DisplayName("rejects a second movie with the same title")
        void rejectsSecondMovieWithSameTitle() {
            givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            assertThatThrownBy(() -> repository.saveAndFlush(aMovie("Dune", "Sci-Fi", AgeRating.PG_13)))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    // Given helpers

    private Movie givenMovie(String title, String genre, AgeRating ageRating) {
        return repository.save(aMovie(title, genre, ageRating));
    }

    private void givenMovies() {
        givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);
        givenMovie("Interstellar", "Adventure", AgeRating.PG_13);
        givenMovie("The Godfather", "Crime", AgeRating.R);
    }

    private static Movie aMovie(String title, String genre, AgeRating ageRating) {
        return new Movie(
                title,
                "A young heir on a desert planet",
                155,
                genre,
                ageRating,
                LocalDate.of(2021, 10, 22)
        );
    }

    private static PageRequest aPage() {
        return PageRequest.of(0, 10, Sort.by("title"));
    }
}
