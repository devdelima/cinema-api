package com.devdelima.cinemaapi.movie.exception;

import com.devdelima.cinemaapi.shared.exception.BusinessException;

public class TitleAlreadyExistsException extends BusinessException {
    public TitleAlreadyExistsException(String title) {
        super("Title already exists: " + title);
    }
}
