package com.devdelima.cinemaapi.room.service;

import com.devdelima.cinemaapi.room.dto.CreateRoomRequestDTO;
import com.devdelima.cinemaapi.room.dto.RoomResponseDTO;
import com.devdelima.cinemaapi.room.dto.UpdateRoomRequestDTO;
import com.devdelima.cinemaapi.room.exception.RoomNameAlreadyExistsException;
import com.devdelima.cinemaapi.room.exception.RoomNotFoundException;
import com.devdelima.cinemaapi.room.model.RoomType;
import com.devdelima.cinemaapi.room.repository.RoomRepository;
import com.devdelima.cinemaapi.room.service.mapper.RoomMapper;
import com.devdelima.cinemaapi.room.service.specification.RoomSpecification;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class RoomService {
    private final RoomRepository roomRepository;

    // Create
    @Transactional
    public RoomResponseDTO create(CreateRoomRequestDTO request) {
        if(roomRepository.existsByNameIgnoreCase(request.name())){
            throw new RoomNameAlreadyExistsException(request.name());
        }

        var room = RoomMapper.toEntity(request);
        var savedRoom = roomRepository.save(room);

        return RoomMapper.toResponse(savedRoom);
    }

    // findById
    public RoomResponseDTO findById(UUID id) {
        var room =  roomRepository.findById(id).orElseThrow(
                () -> new RoomNotFoundException(id));

        return RoomMapper.toResponse(room);
    }

    // Search
    public Page<RoomResponseDTO> search(String name, RoomType type, Pageable pageable) {
        var specification = RoomSpecification.withFilters(name, type);

        return roomRepository.findAll(specification, pageable).map(RoomMapper::toResponse);
    }

    // Update
    @Transactional
    public RoomResponseDTO update(UUID id, UpdateRoomRequestDTO request) {
        var room =  roomRepository.findById(id).orElseThrow(
                () -> new RoomNotFoundException(id));

        if(request.name() != null
                && !request.name().equalsIgnoreCase(room.getName())
                && roomRepository.existsByNameIgnoreCase(request.name())){
            throw new RoomNameAlreadyExistsException(request.name());
        }

        room.update(request);
        return RoomMapper.toResponse(roomRepository.save(room));
    }

    // Delete
    @Transactional
    public void delete(UUID id) {
        var movie = roomRepository.findById(id).orElseThrow(
                () -> new RoomNotFoundException(id));

        roomRepository.delete(movie);
    }
}
