package com.devdelima.cinemaapi.room.service.mapper;

import com.devdelima.cinemaapi.room.dto.CreateRoomRequestDTO;
import com.devdelima.cinemaapi.room.dto.RoomResponseDTO;
import com.devdelima.cinemaapi.room.model.Room;

public class RoomMapper {
    public static RoomResponseDTO toResponse(Room request) {
        return new RoomResponseDTO(
                request.getId(),
                request.getName(),
                request.getCapacity(),
                request.getType(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }

    public static Room toEntity(CreateRoomRequestDTO request) {
        return new Room(
                request.name(),
                request.capacity(),
                request.type()
        );
    }
}
