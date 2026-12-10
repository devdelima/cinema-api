package com.devdelima.cinemaapi.movie.config;

import com.devdelima.cinemaapi.movie.model.AgeRating;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class AgeRatingConverter implements Converter<String, AgeRating> {

    @Override
    public AgeRating convert(String source){
        return AgeRating.forValue(source);
    }
}
