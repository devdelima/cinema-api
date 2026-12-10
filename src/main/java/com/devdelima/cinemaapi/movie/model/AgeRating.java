package com.devdelima.cinemaapi.movie.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;

import java.util.Arrays;


@AllArgsConstructor
public enum AgeRating {
    G("G"),
    PG("PG"),
    PG_13("PG-13"),
    R("R"),
    NC_17("NC-17");

    private final String value;

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static AgeRating forValue(String value) {
        if(value == null){
            return null;
        }

        return Arrays.stream(values())
                .filter(rating -> rating.value.equalsIgnoreCase((value.trim()))
                    || rating.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid age rating: " + value));

    }
}
