package com.devdelima.cinemaapi.room.dto;

import com.devdelima.cinemaapi.room.model.RoomType;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateRoomRequestDTO(
        @Size(max = 100, message = "Name mut have at most 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Name cannot be blank")
        String name,

        @Positive(message = "Capacity must be grater than zero")
        Integer capacity,
        RoomType type
        ) {
}
