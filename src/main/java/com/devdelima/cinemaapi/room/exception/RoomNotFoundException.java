package com.devdelima.cinemaapi.room.exception;

import com.devdelima.cinemaapi.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class RoomNotFoundException extends ResourceNotFoundException {
    public RoomNotFoundException(UUID id) {
        super("Room with id " + id + " not found");
    }

    public RoomNotFoundException(String name) {
        super("Room with name " + name + " not found");
    }
}
