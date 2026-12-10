package com.devdelima.cinemaapi.movie.dto;

import com.devdelima.cinemaapi.movie.model.AgeRating;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateMovieRequestDTO(
        @NotBlank
        @Size(min = 3, max = 100)
        String title,

        @Size(min = 3, max = 500)
        String description,

        @Positive
        int durationMinutes,

        @NotBlank
        @Size(min = 3, max = 25)
        String genre,

        @NotNull
        AgeRating ageRating,

        @NotNull
        LocalDate releaseDate
) {
}
