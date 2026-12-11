package com.devdelima.cinemaapi.movie.service;

import com.devdelima.cinemaapi.movie.dto.CreateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.dto.MovieResponseDTO;
import com.devdelima.cinemaapi.movie.dto.UpdateMovieRequestDto;
import com.devdelima.cinemaapi.movie.exception.MovieNotFoundException;
import com.devdelima.cinemaapi.movie.exception.TitleAlreadyExistsException;
import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.model.Movie;
import com.devdelima.cinemaapi.movie.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    @Nested
    @DisplayName("Create")
    class Create{
        @Test
        @DisplayName("returns the created movie when the title is available")
        void returnCreatedMovieWhenTitleIsAvailable(){
            when(repository.existsByTitleIgnoreCase("Dune")).thenReturn(false);
            when(repository.save(any(Movie.class))).thenReturn(aMovie().build());

            MovieResponseDTO result = service.create(aRequest().build());

            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.genre()).isEqualTo("Sci-Fi");
            assertThat(result.ageRating()).isEqualTo(AgeRating.PG_13);
        }

        @Test
        @DisplayName("rejects a title that already exists")
        void rejectsDuplicatedTitle(){
            when(repository.existsByTitleIgnoreCase("Dune")).thenReturn(true);

            assertThatThrownBy(() -> service.create(aRequest().build()))
                    .isInstanceOf(TitleAlreadyExistsException.class)
                    .hasMessageContaining("Dune");

            verify(repository, never()).save(any(Movie.class));
        }

        @Test
        @DisplayName("returns every field of the created movie")
        void returnsEveryFieldOfTheCreatedMovie(){
            when(repository.existsByTitleIgnoreCase("Dune")).thenReturn(false);
            when(repository.save(any(Movie.class))).thenReturn(aMovie().build());

            MovieResponseDTO result = service.create(aRequest().build());

            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.description()).isEqualTo("A young heir on a desert planet");
            assertThat(result.durationMinutes()).isEqualTo(155);
            assertThat(result.genre()).isEqualTo("Sci-Fi");
            assertThat(result.ageRating()).isEqualTo(AgeRating.PG_13);
            assertThat(result.releaseDate()).isEqualTo(LocalDate.of(2021, 10, 22));
        }

        @Test
        @DisplayName("rejects a title that differs only by case")
        void rejectsTitleThatDiffersOnlyByCase(){
            when(repository.existsByTitleIgnoreCase("dune")).thenReturn(true);

            assertThatThrownBy(() -> service.create(aRequest().withTitle("dune").build()))
                    .isInstanceOf(TitleAlreadyExistsException.class)
                    .hasMessageContaining("dune");

            verify(repository, never()).save(any(Movie.class));
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById{
        @Test
        @DisplayName("returns the movie when it exists")
        void returnsMovieWhenItExists() {
            UUID id = givenMovieExists();
            MovieResponseDTO result = service.findById(id);

            assertThat(result.title()).isEqualTo("Dune");
        }

        @Test
        @DisplayName("throws MovieNotFound when the movie does not exists")
        void throwsMovieNotFoundWhenItDoesNotExist() {
            UUID id = givenMovieDoesNotExist();

            assertThatThrownBy(() -> service.findById(id))
                    .isInstanceOf(MovieNotFoundException.class)
                    .hasMessageContaining(id.toString());
        }

        @Test
        @DisplayName("returns every field of the movie")
        void returnsEveryFieldOfTheMovie(){
            UUID id = givenMovieExists();

            MovieResponseDTO result = service.findById(id);

            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.description()).isEqualTo("A young heir on a desert planet");
            assertThat(result.durationMinutes()).isEqualTo(155);
            assertThat(result.genre()).isEqualTo("Sci-Fi");
            assertThat(result.ageRating()).isEqualTo(AgeRating.PG_13);
            assertThat(result.releaseDate()).isEqualTo(LocalDate.of(2021, 10, 22));
        }
    }

    @Nested
    @DisplayName("search")
    class Search{
        @ParameterizedTest(name = "title={0}, genre={1}, ageRating={2}")
        @MethodSource("filterCombinations")
        @DisplayName("returns matching movies for any filter combination")
        void returnsMatchingMoviesForAnyFilterCombination(String title, String genre, AgeRating ageRating) {
            when(repository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(aMovie().build())));

            Page<MovieResponseDTO> result = service.search(title, genre, ageRating, PageRequest.of(0, 10));
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).title()).isEqualTo("Dune");
        }

        static Stream<Arguments> filterCombinations(){
            return Stream.of(
                    Arguments.of(null, null, null),
                    Arguments.of("Dune", null, null),
                    Arguments.of(null, "Sci-Fi", null),
                    Arguments.of(null, null, AgeRating.PG_13),
                    Arguments.of("Dune", "Sci-Fi", AgeRating.PG_13),
                    Arguments.of("   ", "   ", null)
            );
        }
    }

    @Nested
    @DisplayName("update")
    class Update{
        @Test
        @DisplayName("updates only the provided fields")
        void updatesOnlyTheProvidedFields(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto(
                    "Dune: Part Two", null, null, null, null, null);
            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.title()).isEqualTo("Dune: Part Two");
            assertThat(result.genre()).isEqualTo("Sci-Fi");
            assertThat(result.durationMinutes()).isEqualTo(155);
        }

        @Test
        @DisplayName("updates every field when the request is complete")
        void updatesEveryFieldWhenTheRequestIsComplete(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto(
                    "Interstellar",
                    "Explorers travel through a wormhole",
                    169,
                    "Adventure",
                    AgeRating.PG_13,
                    LocalDate.of(2014, 11, 7));

            when(repository.save(any(Movie.class)))
                    .thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.title()).isEqualTo("Interstellar");
            assertThat(result.description()).isEqualTo("Explorers travel through a wormhole");
            assertThat(result.genre()).isEqualTo("Adventure");
            assertThat(result.durationMinutes()).isEqualTo(169);
            assertThat(result.releaseDate()).isEqualTo(LocalDate.of(2014, 11, 7));
        }

        @Test
        @DisplayName("keeps the movie unchanged when the request is empty")
        void keepTheMovieUnchangedWhenTheRequestIsEmpty(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto(null, null, null, null, null, null);
            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.genre()).isEqualTo("Sci-Fi");
        }

        @Test
        @DisplayName("accepts keeping the same title")
        void acceptsKeepingTheSameTitle(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto("Dune", null, null, null,  null, null);
            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.title()).isEqualTo("Dune");
            verify(repository, never()).existsByTitleIgnoreCase(any());
        }

        @Test
        @DisplayName("rejects a title that belongs to another movie")
        void rejectsATitleThatBelongsToAnotherMovie(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto("Interstellar", null, null, null, null, null);
            when(repository.existsByTitleIgnoreCase("Interstellar")).thenReturn(true);

            assertThatThrownBy(() -> service.update(id, request))
                    .isInstanceOf(TitleAlreadyExistsException.class)
                    .hasMessageContaining("Interstellar");

            verify(repository, never()).save(any(Movie.class));
        }

        @Test
        @DisplayName("throws MovieNotFound when the movie dows no exist")
        void throwsMovieNotFoundWhenTheMovieDoesNotExist(){
            UUID id = givenMovieDoesNotExist();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto("Dune: Part Two", null, null, null, null, null);

            assertThatThrownBy(() -> service.update(id, request))
                    .isInstanceOf(MovieNotFoundException.class)
                    .hasMessageContaining(id.toString());
        }

        @Test
        @DisplayName("accepts the same title with different case")
        void acceptsTheSameTitleWithDifferentCase(){
            UUID id = givenMovieExists();

            UpdateMovieRequestDto request = new UpdateMovieRequestDto("DUNE", null, null, null, null, null);
            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.title()).isEqualTo("DUNE");

            verify(repository, never()).existsByTitleIgnoreCase(any());
        }

        @Test
        @DisplayName("updates only description")
        void updatesOnlyDescription(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto(null, "A new description", null, null, null, null);

            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.description()).isEqualTo("A new description");
            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.genre()).isEqualTo("Sci-Fi");
            assertThat(result.durationMinutes()).isEqualTo(155);
        }

        @Test
        @DisplayName("updates only the duration")
        void updatesOnlyTheDuration(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto(null, null, 180, null, null, null);

            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.genre()).isEqualTo("Sci-Fi");
            assertThat(result.durationMinutes()).isEqualTo(180);
        }

        @Test
        @DisplayName("updates only genre")
        void updatesOnlyGenre(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto(null, null, null, "Drama", null, null);

            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.genre()).isEqualTo("Drama");
            assertThat(result.durationMinutes()).isEqualTo(155);
        }

        @Test
        @DisplayName("updates only the age rating")
        void updatesOnlyTheAgeRating(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto(null, null, null, null, AgeRating.R, null);

            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.ageRating()).isEqualTo(AgeRating.R);
            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.genre()).isEqualTo("Sci-Fi");
        }

        @Test
        @DisplayName("updates only the relase date")
        void updatesOnlyTheRelaseDate(){
            UUID id = givenMovieExists();
            UpdateMovieRequestDto request = new UpdateMovieRequestDto(null, null, null, null, null, LocalDate.of(2024, 3, 1));

            when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));

            MovieResponseDTO result = service.update(id, request);

            assertThat(result.releaseDate()).isEqualTo(LocalDate.of(2024, 3, 1));
            assertThat(result.title()).isEqualTo("Dune");
            assertThat(result.genre()).isEqualTo("Sci-Fi");
            assertThat(result.durationMinutes()).isEqualTo(155);
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete{
        @Test
        @DisplayName("deletes the movies when it exists")
        void deletesMovieWhenItExists() {
            UUID id = givenMovieExists();

            service.delete(id);

            verify(repository).delete(any(Movie.class));
        }

        @Test
        @DisplayName("throws MovieNotFound when the movie does not exist")
        void throwsMovieNotFoundWhenItDoesNotExist() {
            UUID id = givenMovieDoesNotExist();

            assertThatThrownBy(() -> service.delete(id))
                    .isInstanceOf(MovieNotFoundException.class)
                    .hasMessageContaining(id.toString());

            verify(repository, never()).delete(any(Movie.class));
        }
    }

    // Given helpers
    private UUID givenMovieExists(){
        var id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(aMovie().build()));
        return id;
    }

    private UUID givenMovieDoesNotExist(){
        var id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        return id;
    }

    // Test data builders
    private MovieRequestBuilder aRequest(){
        return new MovieRequestBuilder();
    }

    private MovieBuilder aMovie(){
        return new MovieBuilder();
    }

    private static class MovieRequestBuilder{
        private String title = "Dune";
        private String description = "A young heir on a desert planet.";
        private int durationMinutes = 155;
        private String genre = "Sci-Fi";
        private AgeRating ageRating = AgeRating.PG_13;
        private LocalDate releaseDate = LocalDate.of(2021, 10,22);

        MovieRequestBuilder withTitle(String title){
            this.title = title;
            return this;
        }

        CreateMovieRequestDTO build(){
            return new CreateMovieRequestDTO(title, description, durationMinutes, genre, ageRating, releaseDate);
        }
    }

    private static class MovieBuilder{
        private String title = "Dune";
        private String description = "A young heir on a desert planet";
        private int durationMinutes = 155;
        private String genre = "Sci-Fi";
        private AgeRating ageRating = AgeRating.PG_13;
        private LocalDate releaseDate = LocalDate.of(2021, 10,22);

        MovieBuilder withTitle(String title){
            this.title = title;
            return this;
        }

        Movie build(){
            return new Movie(title, description, durationMinutes, genre, ageRating, releaseDate);
        }
    }
}
