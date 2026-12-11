package com.devdelima.cinemaapi.movie.service;

import com.devdelima.cinemaapi.movie.dto.CreateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.dto.MovieResponseDTO;
import com.devdelima.cinemaapi.movie.dto.UpdateMovieRequestDTO;
import com.devdelima.cinemaapi.movie.exception.MovieNotFoundException;
import com.devdelima.cinemaapi.movie.exception.TitleAlreadyExistsException;
import com.devdelima.cinemaapi.movie.model.AgeRating;
import com.devdelima.cinemaapi.movie.repository.MovieRepository;
import com.devdelima.cinemaapi.movie.service.specification.MovieSpecification;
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

    // Find by ID
    public MovieResponseDTO findById(UUID id){
        var movie = movieRepository.findById(id).orElseThrow(
                () -> new MovieNotFoundException(id));

        return MovieMapper.toResponse(movie);
    }


    public Page<MovieResponseDTO> search(String title, String genre, AgeRating ageRating, Pageable pageable){
        var specification = MovieSpecification.withFilters(title, genre, ageRating);

        return movieRepository.findAll(specification, pageable).map(MovieMapper::toResponse);
    }

    // Update movie
    @Transactional
    public MovieResponseDTO update(UUID id, UpdateMovieRequestDTO request){
        var movie = movieRepository.findById(id).orElseThrow(
                () -> new MovieNotFoundException(id));

        if(request.title() != null
                && !request.title().equalsIgnoreCase(movie.getTitle())
                && movieRepository.existsByTitleIgnoreCase(request.title())){
            throw new TitleAlreadyExistsException(request.title());
        }

        movie.update(request);

        return MovieMapper.toResponse(movieRepository.save(movie));
    }

    // Delete movie
    @Transactional
    public void delete(UUID id){
        var movie = movieRepository.findById(id).orElseThrow(
                () -> new MovieNotFoundException(id));
        movieRepository.delete(movie);
    }
}
