package com.devdelima.cinemaapi.movie.dto;

import com.devdelima.cinemaapi.movie.model.AgeRating;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateMovieRequestDto (

        @Size(max = 100, message = "Title must have at most 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title cannot be blank")
        String title,

        @Size(max = 1000, message = "Description must have at most 1000 characters")
        @Pattern(regexp = ".*\\S.*", message = "Description cannot be blank")
        String description,

        @Positive(message = "Duration must be greater than zero")
        Integer durationMinutes,

        @Pattern(regexp = ".*\\S.*", message = "Genre cannot be blank")
        @Size(max = 25, message = "Genre must have at most 25 characters")
        String genre,

        AgeRating ageRating,
        LocalDate releaseDate
)
{
}
