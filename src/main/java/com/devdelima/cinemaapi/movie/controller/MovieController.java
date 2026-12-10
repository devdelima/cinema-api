package com.devdelima.cinemaapi.movie.controller;

import com.devdelima.cinemaapi.movie.dto.CreateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.dto.MovieResponseDTO;
import com.devdelima.cinemaapi.movie.dto.UpdateMovieRequestDto;
import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.service.MovieService;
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

    @PostMapping
    public ResponseEntity<MovieResponseDTO> create(@RequestBody @Valid CreateMovieRequestDTO request){
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<MovieResponseDTO>> findAll(@PageableDefault(size = 10, sort = "title") Pageable pageable){
        return ResponseEntity.ok(movieService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> findById(@PathVariable UUID id){
        return ResponseEntity.ok(movieService.findById(id));
    }

    @GetMapping("/title")
    public ResponseEntity<MovieResponseDTO> findByTitle(@RequestParam String title){
        return ResponseEntity.ok(movieService.findByTitle(title));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<MovieResponseDTO>> searchByTitle(@RequestParam String title, @PageableDefault(size = 10, sort = "title") Pageable pageable){
        return ResponseEntity.ok(movieService.searchByTitle(title, pageable));
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<Page<MovieResponseDTO>> searchByGenre(
            @PathVariable String genre, @PageableDefault(size = 10, sort = "title") Pageable pageable){
        return ResponseEntity.ok(movieService.searchByGenre(genre, pageable));
    }

    @GetMapping("/age-rating/{ageRating}")
    public ResponseEntity<Page<MovieResponseDTO>> searchByAgeRating(
            @PathVariable AgeRating ageRating, @PageableDefault(size = 10, sort = "title") Pageable pageable){
        return ResponseEntity.ok(movieService.searchByAgeRating(ageRating, pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> update(
            @PathVariable UUID id, @RequestBody @Valid UpdateMovieRequestDto request){
        return ResponseEntity.ok(movieService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        movieService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
