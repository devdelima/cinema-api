package com.devdelima.cinemaapi.movie.dto;

import com.devdelima.cinemaapi.movie.model.AgeRating;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateMovieRequestDto (
        @Size(max = 100, message = "Title must have at most 100 characters")
        @NotBlank(message = "Title cannot be blank")
        String title,

        @Size(max = 1000, message = "Description must have at most 1000 characters")
        @NotBlank(message = "Description cannot be blank")
        String description,

        @Positive(message = "Duration must be grater than zero")
        Integer durationMinutes,

        @NotBlank(message = "Genre cannot be blank")
        String genre,
        AgeRating ageRating,
        LocalDate releaseDate
)
{
}
