package com.devdelima.cinemaapi.movie.exception;

import com.devdelima.cinemaapi.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class MovieNotFoundException extends ResourceNotFoundException {
    public MovieNotFoundException(UUID id) {
        super("Movie with id " + id + " not found");
    }

    public MovieNotFoundException(String title) {
        super("Movie with title " + title + " not found");
    }
}
