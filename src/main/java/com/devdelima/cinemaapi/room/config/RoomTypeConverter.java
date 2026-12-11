package com.devdelima.cinemaapi.room.config;

import com.devdelima.cinemaapi.room.model.RoomType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class RoomTypeConverter implements Converter<String, RoomType> {
    @Override
    public RoomType convert(String source) {
        return RoomType.valueOf(source);
    }
}
