package com.devdelima.cinemaapi.movie.service;

import com.devdelima.cinemaapi.movie.dto.CreateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.dto.MovieResponseDTO;
import com.devdelima.cinemaapi.movie.dto.UpdateMovieRequestDto;
import com.devdelima.cinemaapi.movie.exception.MovieNotFoundException;
import com.devdelima.cinemaapi.movie.exception.TitleAlreadyExistsException;
import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.repository.MovieRepository;
import com.devdelima.cinemaapi.movie.service.mapper.MovieMapper;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class MovieService {
    private final MovieRepository movieRepository;

    // Create
    @Transactional
    public MovieResponseDTO create(CreateMovieRequestDTO request){
        var exists = movieRepository.existsByTitleIgnoreCase(request.title());

        if(exists){
            throw new TitleAlreadyExistsException(request.title());
        }

        var movie = MovieMapper.toEntity(request);

        var savedMovie = movieRepository.save(movie);

        return MovieMapper.toResponse(savedMovie);
    }

    // Find all
    public Page<MovieResponseDTO> findAll(Pageable pageable){
        return movieRepository.findAll(pageable).map(MovieMapper::toResponse);
    }

    // Find by ID
    public MovieResponseDTO findById(UUID id){
        var movie = movieRepository.findById(id).orElseThrow(
                () -> new MovieNotFoundException(id));

        return MovieMapper.toResponse(movie);
    }

    //Find by exactly title
    public MovieResponseDTO findByTitle(String title){
        var movie = movieRepository.findByTitle(title).orElseThrow(
                () -> new MovieNotFoundException(title));

        return MovieMapper.toResponse(movie);
    }

    // Find by title containing
    public Page<MovieResponseDTO> searchByTitle(String title, Pageable pageable){
        var movies = movieRepository.findByTitleContainingIgnoreCase(title, pageable);

        return movies.map(MovieMapper::toResponse);
    }

    // Find by gender
    public Page<MovieResponseDTO> searchByGenre(String genre, Pageable pageable){
        var movies = movieRepository.findByGenre(genre, pageable);

        return movies.map(MovieMapper::toResponse);
    }

    // Find by age rating
    public Page<MovieResponseDTO> searchByAgeRating(AgeRating ageRating, Pageable pageable){
        var movies = movieRepository.findByAgeRating(ageRating, pageable);

        return movies.map(MovieMapper::toResponse);
    }

    // Update movie
    @Transactional
    public MovieResponseDTO update(UUID id, UpdateMovieRequestDto request){
        var movie = movieRepository.findById(id).orElseThrow(
                () -> new MovieNotFoundException(id));

        movie.update(request);

        var updatedMovie = movieRepository.save(movie);
        return MovieMapper.toResponse(updatedMovie);
    }

    // Delete movie
    @Transactional
    public void delete(UUID id){
        movieRepository.deleteById(id);
    }
}
