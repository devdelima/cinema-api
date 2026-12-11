package com.devdelima.cinemaapi.room.exception;

import com.devdelima.cinemaapi.shared.exception.BusinessException;

public class NameAlreadyExistsException extends BusinessException {
    public NameAlreadyExistsException(String name) {
        super("Name already exists: " + name);
    }
}
