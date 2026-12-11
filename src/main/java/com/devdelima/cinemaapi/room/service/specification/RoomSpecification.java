package com.devdelima.cinemaapi.room.service.specification;

import com.devdelima.cinemaapi.room.model.Room;
import com.devdelima.cinemaapi.room.model.RoomType;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class RoomSpecification {
    private RoomSpecification(){}

    public static Specification<Room> withFilters(String name, RoomType type){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            // Filter by name
            if(name != null  && !name.isBlank()){
                predicates = criteriaBuilder.and(
                        predicates, criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("name")),
                                "%" + name.toLowerCase(Locale.ROOT) + "%"
                        ));
            }

            // Filter by type
            if(type != null){
                predicates = criteriaBuilder.and(
                        predicates, criteriaBuilder.equal(
                                root.get("type"), type
                        ));
            }

            return predicates;
        };
    }
}
