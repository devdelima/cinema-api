package com.devdelima.cinemaapi.room.dto;

import com.devdelima.cinemaapi.room.model.RoomType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateRoomRequestDTO(
        @NotBlank
        @Size(min = 1, max = 100)
        String name,

        @NotNull
        @Positive
        int capacity,

        @NotNull
        RoomType type
) {
}
