package com.devdelima.cinemaapi.movie.dto;

import com.devdelima.cinemaapi.movie.model.AgeRating;

import java.time.LocalDate;

public record UpdateMovieRequestDto (
        String title,
        String description,
        Integer durationMinutes,
        String genre,
        AgeRating ageRating,
        LocalDate releaseDate
)
{
}
