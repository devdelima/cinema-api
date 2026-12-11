package com.devdelima.cinemaapi.room.dto;

import com.devdelima.cinemaapi.room.model.RoomType;

import java.time.Instant;
import java.util.UUID;

public record RoomResponseDTO(
        UUID id,
        String name,
        int capacity,
        RoomType type,
        Instant createdAt,
        Instant updatedAt
) {
}
