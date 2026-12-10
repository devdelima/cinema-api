package com.devdelima.cinemaapi.movie.controller;

import com.devdelima.cinemaapi.movie.dto.CreateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.dto.MovieResponseDTO;
import com.devdelima.cinemaapi.movie.dto.UpdateMovieRequestDto;
import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.service.MovieService;
import com.devdelima.cinemaapi.shared.response.ApiResponse;
import com.devdelima.cinemaapi.shared.response.ApiResponseFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService movieService;
    private final ApiResponseFactory responseFactory;

    @PostMapping
    public ResponseEntity<ApiResponse<MovieResponseDTO>> create(@RequestBody @Valid CreateMovieRequestDTO request, HttpServletRequest httpRequest){
        return responseFactory.success(
                HttpStatus.CREATED,
                "Movie created successfully",
                httpRequest,
                movieService.create(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<MovieResponseDTO>>> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) AgeRating ageRating,
            @PageableDefault(size = 10, sort = "title") Pageable pageable,
            HttpServletRequest httpRequest){

        return responseFactory.success(
                HttpStatus.OK,
                "Movies retrieved successfully",
                httpRequest,
                movieService.search(title, genre, ageRating, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MovieResponseDTO>> findById(@PathVariable UUID id, HttpServletRequest httpRequest){
        return responseFactory.success(
                HttpStatus.OK,
                "Movie retrieved successfully",
                httpRequest,
                movieService.findById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<MovieResponseDTO>> update(
            @PathVariable UUID id, @RequestBody @Valid UpdateMovieRequestDto request, HttpServletRequest httpRequest){
        return responseFactory.success(
                HttpStatus.OK,
                "Movie updated successfully",
                httpRequest,
                movieService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        movieService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
