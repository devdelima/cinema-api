package com.devdelima.cinemaapi.movie.model;

import com.devdelima.cinemaapi.movie.dto.UpdateMovieRequestDto;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "movies")
@Getter
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    @Column(name = "genre", nullable = false, length = 25)
    private String genre;

    @Column(name = "age_rating", nullable = false, length = 5)
    @Enumerated(EnumType.STRING)
    private AgeRating ageRating;

    @Column(name = "release_date", nullable = false)
    private LocalDate releaseDate;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    protected  Movie() {}

    public Movie(String title, String description, int durationMinutes, String genre, AgeRating ageRating, LocalDate releaseDate) {
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.genre = genre;
        this.ageRating = ageRating;
        this.releaseDate = releaseDate;
    }

    public void update(UpdateMovieRequestDto request){
        if(request.title() != null){
            this.title = request.title();
        }

        if(request.description() != null){
            this.description = request.description();
        }

        if(request.durationMinutes() != null){
            this.durationMinutes = request.durationMinutes();
        }

        if(request.genre() != null){
            this.genre = request.genre();
        }

        if(request.ageRating() != null){
            this.ageRating = request.ageRating();
        }

        if(request.releaseDate() != null){
            this.releaseDate = request.releaseDate();
        }
    }
}
