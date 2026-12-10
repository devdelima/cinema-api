package com.devdelima.cinemaapi.movie.service.mapper;

import com.devdelima.cinemaapi.movie.dto.CreateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.dto.MovieResponseDTO;
import com.devdelima.cinemaapi.movie.model.Movie;

public class MovieMapper {
    public static MovieResponseDTO toResponse(Movie movie) {
        return new MovieResponseDTO(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getDurationMinutes(),
                movie.getGenre(),
                movie.getAgeRating(),
                movie.getReleaseDate(),
                movie.getCreatedAt(),
                movie.getUpdatedAt()
        );
    }

    public static Movie toEntity(CreateMovieRequestDTO request) {
        return new Movie(
                request.title(),
                request.description(),
                request.durationMinutes(),
                request.genre(),
                request.ageRating(),
                request.releaseDate()
        );
    }
}
