package com.devdelima.cinemaapi.room.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.AllArgsConstructor;

import java.util.Arrays;

@AllArgsConstructor
public enum RoomType {
    STANDART("2D"),
    THREE_D("3D"),
    IMAX("IMAX"),
    VIP("VIP");

    private final String value;

    public String getValue() {
        return value;
    }

    @JsonCreator
    public static RoomType fromValue(String value) {
        if(value == null){
            return null;
        }

        return Arrays.stream(values())
                .filter(t -> t.value.equalsIgnoreCase(value.trim())
                        || t.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid RoomType value: " + value));
    }
}
