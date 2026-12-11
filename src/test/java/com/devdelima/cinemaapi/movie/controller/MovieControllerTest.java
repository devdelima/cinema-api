package com.devdelima.cinemaapi.movie.controller;

import com.devdelima.cinemaapi.movie.dto.CreateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.dto.UpdateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.model.Movie;
import com.devdelima.cinemaapi.movie.repository.MovieRepository;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest(properties = "spring.autoconfigure.exclude="
        + "org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration,"
        + "org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration,"
        + "org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration,"
        + "org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration")
@AutoConfigureMockMvc
@Transactional
@DisplayName("MovieController")
public class MovieControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private MovieRepository repository;

    @Nested
    @DisplayName("POST /api/movies")
    class Create {

        @Test
        @DisplayName("creates the movie and returns 201 with the ApiResponse envelope")
        void createsMovieAndReturns201() throws Exception {
            mockMvc.perform(post("/api/movies")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(aRequest().build())))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value(201))
                    .andExpect(jsonPath("$.message").value("Movie created successfully"))
                    .andExpect(jsonPath("$.path").value("/api/movies"))
                    .andExpect(jsonPath("$.data.id").exists())
                    .andExpect(jsonPath("$.data.title").value("Dune"))
                    .andExpect(jsonPath("$.data.genre").value("Sci-Fi"))
                    .andExpect(jsonPath("$.data.ageRating").value("PG-13"))
                    .andExpect(jsonPath("$.data.releaseDate").value("2021-10-22"));

            assertThat(repository.count()).isEqualTo(1);
        }

        @Test
        @DisplayName("rejects a title that already exists with 409")
        void rejectsDuplicateTitle() throws Exception {
            givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(post("/api/movies")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(aRequest().build())))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.error").value("Conflict"))
                    .andExpect(jsonPath("$.message").value("Title already exists: Dune"));
        }

        @Test
        @DisplayName("rejects a duplicate title ignoring case with 409")
        void rejectsDuplicateTitleIgnoringCase() throws Exception {
            givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(post("/api/movies")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(aRequest().withTitle("dune").build())))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Title already exists: dune"));
        }

        @ParameterizedTest(name = "{1}")
        @MethodSource("invalidCreateRequests")
        @DisplayName("rejects an invalid create request with 400")
        void rejectsInvalidCreateRequest(CreateMovieRequestDTO request, String expectedError) throws Exception {
            mockMvc.perform(post("/api/movies")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.error").value("Bad Request"))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.path").value("/api/movies"))
                    .andExpect(jsonPath("$.errors", hasItem(expectedError)));
        }

        static Stream<Arguments> invalidCreateRequests() {
            return Stream.of(
                    Arguments.of(aRequest().withTitle("").build(), "title: must not be blank"),
                    Arguments.of(aRequest().withTitle("ab").build(), "title: size must be between 3 and 100"),
                    Arguments.of(aRequest().withTitle("D".repeat(101)).build(), "title: size must be between 3 and 100"),
                    Arguments.of(aRequest().withDescription("ab").build(), "description: size must be between 3 and 500"),
                    Arguments.of(aRequest().withDescription("D".repeat(501)).build(), "description: size must be between 3 and 500"),
                    Arguments.of(aRequest().withDurationMinutes(0).build(), "durationMinutes: must be greater than 0"),
                    Arguments.of(aRequest().withDurationMinutes(-10).build(), "durationMinutes: must be greater than 0"),
                    Arguments.of(aRequest().withGenre("").build(), "genre: must not be blank"),
                    Arguments.of(aRequest().withGenre("ab").build(), "genre: size must be between 3 and 25"),
                    Arguments.of(aRequest().withAgeRating(null).build(), "ageRating: must not be null"),
                    Arguments.of(aRequest().withReleaseDate(null).build(), "releaseDate: must not be null")
            );
        }

        @Test
        @DisplayName("rejects a body with a wrong field type with 400")
        void rejectsBodyWithWrongFieldType() throws Exception {
            var malformedBody = """
                    {"title": "Dune", "description": "A young heir on a desert planet",
                     "durationMinutes": "two hours", "genre": "Sci-Fi",
                     "ageRating": "PG-13", "releaseDate": "2021-10-22"}""";

            mockMvc.perform(post("/api/movies")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(malformedBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Malformed or invalid request body"));
        }

        @Test
        @DisplayName("rejects an unknown age rating in the body with 400")
        void rejectsUnknownAgeRatingInBody() throws Exception {
            var bodyWithInvalidRating = """
                    {"title": "Dune", "description": "A young heir on a desert planet",
                     "durationMinutes": 155, "genre": "Sci-Fi",
                     "ageRating": "XYZ", "releaseDate": "2021-10-22"}""";

            mockMvc.perform(post("/api/movies")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(bodyWithInvalidRating))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Malformed or invalid request body"));
        }

        @Test
        @DisplayName("rejects an empty body with 400")
        void rejectsEmptyBody() throws Exception {
            mockMvc.perform(post("/api/movies")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Malformed or invalid request body"));
        }
    }

    @Nested
    @DisplayName("GET /api/movies")
    class Search {

        @Test
        @DisplayName("returns all movies sorted by title when there are no filters")
        void returnsAllMoviesWhenNoFilters() throws Exception {
            givenMovies();

            mockMvc.perform(get("/api/movies"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Movies retrieved successfully"))
                    .andExpect(jsonPath("$.data.totalElements").value(3))
                    .andExpect(jsonPath("$.data.content", hasSize(3)))
                    .andExpect(jsonPath("$.data.content[0].title").value("Dune"))
                    .andExpect(jsonPath("$.data.content[1].title").value("Interstellar"))
                    .andExpect(jsonPath("$.data.content[2].title").value("The Godfather"));
        }

        @Test
        @DisplayName("returns only the movies whose title contains the filter, ignoring case")
        void returnsMoviesFilteredByTitle() throws Exception {
            givenMovies();

            mockMvc.perform(get("/api/movies").param("title", "dun"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalElements").value(1))
                    .andExpect(jsonPath("$.data.content[0].title").value("Dune"));
        }

        @Test
        @DisplayName("returns only the movies of the genre, ignoring case")
        void returnsMoviesFilteredByGenre() throws Exception {
            givenMovies();

            mockMvc.perform(get("/api/movies").param("genre", "sci-fi"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalElements").value(1))
                    .andExpect(jsonPath("$.data.content[0].title").value("Dune"));
        }

        @ParameterizedTest(name = "ageRating={0}")
        @MethodSource("acceptedAgeRatingValues")
        @DisplayName("accepts every spelling of PG-13 as a query parameter")
        void acceptsEverySpellingOfPg13(String ageRating) throws Exception {
            givenMovies();

            mockMvc.perform(get("/api/movies").param("ageRating", ageRating))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalElements").value(2));
        }

        static Stream<Arguments> acceptedAgeRatingValues() {
            return Stream.of(
                    Arguments.of("PG-13"),
                    Arguments.of("pg-13"),
                    Arguments.of("PG_13")
            );
        }

        @Test
        @DisplayName("returns only the movies that match all filters combined")
        void returnsMoviesMatchingAllFilters() throws Exception {
            givenMovies();

            mockMvc.perform(get("/api/movies")
                            .param("title", "inter")
                            .param("genre", "adventure")
                            .param("ageRating", "PG-13"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalElements").value(1))
                    .andExpect(jsonPath("$.data.content[0].title").value("Interstellar"));
        }

        @Test
        @DisplayName("returns an empty page when nothing matches")
        void returnsEmptyPageWhenNothingMatches() throws Exception {
            givenMovies();

            mockMvc.perform(get("/api/movies").param("title", "zzz"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalElements").value(0))
                    .andExpect(jsonPath("$.data.content", hasSize(0)));
        }

        @Test
        @DisplayName("paginates the results")
        void paginatesResults() throws Exception {
            givenMovies();

            mockMvc.perform(get("/api/movies").param("size", "2").param("page", "0"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalElements").value(3))
                    .andExpect(jsonPath("$.data.content", hasSize(2)))
                    .andExpect(jsonPath("$.data.content[0].title").value("Dune"));

            mockMvc.perform(get("/api/movies").param("size", "2").param("page", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content", hasSize(1)))
                    .andExpect(jsonPath("$.data.content[0].title").value("The Godfather"));
        }

        @Test
        @DisplayName("rejects an unknown age rating in the query with 400")
        void rejectsUnknownAgeRatingInQuery() throws Exception {
            mockMvc.perform(get("/api/movies").param("ageRating", "XYZ"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value("Invalid value for parameter: ageRating"));
        }
    }

    @Nested
    @DisplayName("GET /api/movies/{id}")
    class FindById {

        @Test
        @DisplayName("returns the movie when it exists")
        void returnsMovieWhenItExists() throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(get("/api/movies/" + movie.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Movie retrieved successfully"))
                    .andExpect(jsonPath("$.data.id").value(movie.getId().toString()))
                    .andExpect(jsonPath("$.data.title").value("Dune"));
        }

        @Test
        @DisplayName("returns 404 when the movie does not exist")
        void returnsNotFoundWhenMovieDoesNotExist() throws Exception {
            var id = UUID.randomUUID();

            mockMvc.perform(get("/api/movies/" + id))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.error").value("Not Found"))
                    .andExpect(jsonPath("$.message").value("Movie with id " + id + " not found"))
                    .andExpect(jsonPath("$.path").value("/api/movies/" + id));
        }

        @Test
        @DisplayName("rejects a non-UUID id with 400")
        void rejectsNonUuidId() throws Exception {
            mockMvc.perform(get("/api/movies/abc"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Invalid value for parameter: id"));
        }
    }

    @Nested
    @DisplayName("PATCH /api/movies/{id}")
    class Update {

        @Test
        @DisplayName("updates only the provided fields")
        void updatesOnlyProvidedFields() throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(patch("/api/movies/" + movie.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(anUpdateRequest().withTitle("Dune: Part Two").build())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Movie updated successfully"))
                    .andExpect(jsonPath("$.data.title").value("Dune: Part Two"))
                    .andExpect(jsonPath("$.data.genre").value("Sci-Fi"))
                    .andExpect(jsonPath("$.data.durationMinutes").value(155));
        }

        @Test
        @DisplayName("updates every field when the request is complete")
        void updatesEveryFieldWhenRequestIsComplete() throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(patch("/api/movies/" + movie.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(anUpdateRequest()
                                    .withTitle("Interstellar")
                                    .withDescription("Explorers travel through a wormhole")
                                    .withDurationMinutes(169)
                                    .withGenre("Adventure")
                                    .withAgeRating(AgeRating.PG_13)
                                    .withReleaseDate(LocalDate.of(2014, 11, 7))
                                    .build())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.title").value("Interstellar"))
                    .andExpect(jsonPath("$.data.description").value("Explorers travel through a wormhole"))
                    .andExpect(jsonPath("$.data.durationMinutes").value(169))
                    .andExpect(jsonPath("$.data.genre").value("Adventure"))
                    .andExpect(jsonPath("$.data.releaseDate").value("2014-11-07"));
        }

        @Test
        @DisplayName("keeps the movie unchanged when the request is empty")
        void keepsMovieUnchangedWhenRequestIsEmpty() throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(patch("/api/movies/" + movie.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.title").value("Dune"))
                    .andExpect(jsonPath("$.data.genre").value("Sci-Fi"));
        }

        @Test
        @DisplayName("accepts keeping the same title")
        void acceptsKeepingTheSameTitle() throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(patch("/api/movies/" + movie.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(anUpdateRequest().withTitle("Dune").build())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.title").value("Dune"));
        }

        @Test
        @DisplayName("rejects a title that belongs to another movie with 409")
        void rejectsTitleBelongingToAnotherMovie() throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);
            givenMovie("Interstellar", "Adventure", AgeRating.PG_13);

            mockMvc.perform(patch("/api/movies/" + movie.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(anUpdateRequest().withTitle("Interstellar").build())))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Title already exists: Interstellar"));
        }

        @Test
        @DisplayName("returns 404 when the movie does not exist")
        void returnsNotFoundWhenMovieDoesNotExist() throws Exception {
            var id = UUID.randomUUID();

            mockMvc.perform(patch("/api/movies/" + id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(anUpdateRequest().withTitle("Dune: Part Two").build())))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Movie with id " + id + " not found"));
        }

        @ParameterizedTest(name = "{1}")
        @MethodSource("invalidUpdateRequests")
        @DisplayName("rejects an invalid update request with 400")
        void rejectsInvalidUpdateRequest(UpdateMovieRequestDTO request, String expectedError) throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(patch("/api/movies/" + movie.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.errors", hasItem(expectedError)));
        }

        static Stream<Arguments> invalidUpdateRequests() {
            return Stream.of(
                    Arguments.of(anUpdateRequest().withTitle("D".repeat(101)).build(), "title: Title must have at most 100 characters"),
                    Arguments.of(anUpdateRequest().withTitle("   ").build(), "title: Title cannot be blank"),
                    Arguments.of(anUpdateRequest().withDescription("D".repeat(1001)).build(), "description: Description must have at most 1000 characters"),
                    Arguments.of(anUpdateRequest().withDescription("   ").build(), "description: Description cannot be blank"),
                    Arguments.of(anUpdateRequest().withDurationMinutes(0).build(), "durationMinutes: Duration must be greater than zero"),
                    Arguments.of(anUpdateRequest().withDurationMinutes(-5).build(), "durationMinutes: Duration must be greater than zero"),
                    Arguments.of(anUpdateRequest().withGenre("G".repeat(26)).build(), "genre: Genre must have at most 25 characters"),
                    Arguments.of(anUpdateRequest().withGenre("   ").build(), "genre: Genre cannot be blank")
            );
        }

        @Test
        @DisplayName("rejects a malformed body with 400")
        void rejectsMalformedBody() throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(patch("/api/movies/" + movie.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\": "))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Malformed or invalid request body"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/movies/{id}")
    class Delete {

        @Test
        @DisplayName("deletes the movie and returns 204 with no body")
        void deletesMovieAndReturns204() throws Exception {
            var movie = givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);

            mockMvc.perform(delete("/api/movies/" + movie.getId()))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));

            assertThat(repository.findById(movie.getId())).isEmpty();
        }

        @Test
        @DisplayName("returns 404 when the movie does not exist")
        void returnsNotFoundWhenMovieDoesNotExist() throws Exception {
            var id = UUID.randomUUID();

            mockMvc.perform(delete("/api/movies/" + id))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Movie with id " + id + " not found"));
        }
    }

    // Given helpers

    private Movie givenMovie(String title, String genre, AgeRating ageRating) {
        return repository.save(new Movie(
                title,
                "A young heir on a desert planet",
                155,
                genre,
                ageRating,
                LocalDate.of(2021, 10, 22)
        ));
    }

    private void givenMovies() {
        givenMovie("Dune", "Sci-Fi", AgeRating.PG_13);
        givenMovie("Interstellar", "Adventure", AgeRating.PG_13);
        givenMovie("The Godfather", "Crime", AgeRating.R);
    }

    private String toJson(Object value) {
        return jsonMapper.writeValueAsString(value);
    }

    // Test data builders

    private static CreateRequestBuilder aRequest() {
        return new CreateRequestBuilder();
    }

    private static UpdateRequestBuilder anUpdateRequest() {
        return new UpdateRequestBuilder();
    }

    private static class CreateRequestBuilder {
        private String title = "Dune";
        private String description = "A young heir on a desert planet";
        private int durationMinutes = 155;
        private String genre = "Sci-Fi";
        private AgeRating ageRating = AgeRating.PG_13;
        private LocalDate releaseDate = LocalDate.of(2021, 10, 22);

        CreateRequestBuilder withTitle(String title) {
            this.title = title;
            return this;
        }

        CreateRequestBuilder withDescription(String description) {
            this.description = description;
            return this;
        }

        CreateRequestBuilder withDurationMinutes(int durationMinutes) {
            this.durationMinutes = durationMinutes;
            return this;
        }

        CreateRequestBuilder withGenre(String genre) {
            this.genre = genre;
            return this;
        }

        CreateRequestBuilder withAgeRating(AgeRating ageRating) {
            this.ageRating = ageRating;
            return this;
        }

        CreateRequestBuilder withReleaseDate(LocalDate releaseDate) {
            this.releaseDate = releaseDate;
            return this;
        }

        CreateMovieRequestDTO build() {
            return new CreateMovieRequestDTO(
                    title, description, durationMinutes, genre, ageRating, releaseDate);
        }
    }

    private static class UpdateRequestBuilder {
        private String title;
        private String description;
        private Integer durationMinutes;
        private String genre;
        private AgeRating ageRating;
        private LocalDate releaseDate;

        UpdateRequestBuilder withTitle(String title) {
            this.title = title;
            return this;
        }

        UpdateRequestBuilder withDescription(String description) {
            this.description = description;
            return this;
        }

        UpdateRequestBuilder withDurationMinutes(Integer durationMinutes) {
            this.durationMinutes = durationMinutes;
            return this;
        }

        UpdateRequestBuilder withGenre(String genre) {
            this.genre = genre;
            return this;
        }

        UpdateRequestBuilder withAgeRating(AgeRating ageRating) {
            this.ageRating = ageRating;
            return this;
        }

        UpdateRequestBuilder withReleaseDate(LocalDate releaseDate) {
            this.releaseDate = releaseDate;
            return this;
        }

        UpdateMovieRequestDTO build() {
            return new UpdateMovieRequestDTO(
                    title, description, durationMinutes, genre, ageRating, releaseDate);
        }
    }
}
