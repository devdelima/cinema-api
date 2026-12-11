package com.devdelima.cinemaapi.room.exception;

import com.devdelima.cinemaapi.shared.exception.BusinessException;

public class RoomNameAlreadyExistsException extends BusinessException {
    public RoomNameAlreadyExistsException(String name) {
        super("Name already exists: " + name);
    }
}
