package com.devdelima.cinemaapi.movie.controller;

import com.devdelima.cinemaapi.movie.dto.CreateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.dto.MovieResponseDTO;
import com.devdelima.cinemaapi.movie.dto.UpdateMovieRequestDto;
import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.service.MovieService;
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
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService movieService;

    @PostMapping
    public ResponseEntity<MovieResponseDTO> create(@RequestBody @Valid CreateMovieRequestDTO request){
        var response =  movieService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<MovieResponseDTO>> findAll(@PageableDefault(size = 10, sort = "title") Pageable pageable){
        var response = movieService.findAll(pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> findById(@PathVariable UUID id){
        var response =  movieService.findById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/title/{title}")
    public ResponseEntity<MovieResponseDTO> findByTitle(@PathVariable String title){
        var response =  movieService.findByTitle(title);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<MovieResponseDTO>> searchByTitle(
            @RequestParam String title, @PageableDefault(size = 10, sort = "title") Pageable pageable){

        var response = movieService.searchByTitle(title, pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<Page<MovieResponseDTO>> searchByGenre(
            @PathVariable String genre, @PageableDefault(size = 10, sort = "title") Pageable pageable){
        var response = movieService.searchByGenre(genre, pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/age-rating/{ageRating}")
    public ResponseEntity<Page<MovieResponseDTO>> searchByAgeRating(
            @PathVariable AgeRating ageRating, @PageableDefault(size = 10, sort = "title") Pageable pageable){
        var response = movieService.searchByAgeRating(ageRating, pageable);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> update(
            @PathVariable UUID id, @RequestBody UpdateMovieRequestDto request){
        var response =  movieService.update(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        movieService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
