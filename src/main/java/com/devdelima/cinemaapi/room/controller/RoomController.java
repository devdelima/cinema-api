package com.devdelima.cinemaapi.room.controller;

import com.devdelima.cinemaapi.room.dto.CreateRoomRequestDTO;
import com.devdelima.cinemaapi.room.dto.RoomResponseDTO;
import com.devdelima.cinemaapi.room.dto.UpdateRoomRequestDTO;
import com.devdelima.cinemaapi.room.model.RoomType;
import com.devdelima.cinemaapi.room.service.RoomService;
import com.devdelima.cinemaapi.shared.response.ApiResponse;
import com.devdelima.cinemaapi.shared.response.ApiResponseFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;
    private final ApiResponseFactory responseFactory;

    @PostMapping
    public ResponseEntity<ApiResponse<RoomResponseDTO>> create(@RequestBody @Valid CreateRoomRequestDTO request, HttpServletRequest httpRequest){
        return responseFactory.success(
                HttpStatus.CREATED,
                "Room created successfully",
                httpRequest,
                roomService.create(request)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomResponseDTO>> findById(@PathVariable UUID id, HttpServletRequest httpRequest){
        return responseFactory.success(
                HttpStatus.OK,
                "Room retrieved successfully",
                httpRequest,
                roomService.findById(id)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<RoomResponseDTO>>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) RoomType type,
            @PageableDefault(size = 10, sort = "name") Pageable pageable,
            HttpServletRequest httpRequest){
        return responseFactory.success(
                HttpStatus.OK,
                "Rooms retrieved successfully",
                httpRequest,
                roomService.search(name, type, pageable)
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomResponseDTO>> update(@PathVariable UUID id, @RequestBody @Valid UpdateRoomRequestDTO request, HttpServletRequest httpRequest){
        return responseFactory.success(
                HttpStatus.OK,
                "Room updated successfully",
                httpRequest,
                roomService.update(id,request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
