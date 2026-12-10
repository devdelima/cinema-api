package com.devdelima.cinemaapi.movie.dto;

import com.devdelima.cinemaapi.movie.model.AgeRating;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record MovieResponseDTO(
        UUID id,
        String title,
        String description,
        int durationMinutes,
        String genre,
        AgeRating ageRating,
        LocalDate releaseDate,
        Instant createdAt,
        Instant updatedAt
) {
}
