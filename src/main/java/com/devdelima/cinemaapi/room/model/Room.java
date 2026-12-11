package com.devdelima.cinemaapi.room.model;

import com.devdelima.cinemaapi.room.dto.UpdateRoomRequestDTO;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rooms")
@Getter
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "type", nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    private RoomType type;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    protected Room(){}

    public Room(String name, int capacity, RoomType type) {
        this.name = name;
        this.capacity = capacity;
        this.type = type;
    }

    public void updated(UpdateRoomRequestDTO request){
        if(request.name() != null){
            this.name = request.name();
        }

        if(request.capacity() != null || request.capacity() >= 0){
            this.capacity = request.capacity();
        }

        if(request.type() != null){
            this.type = request.type();
        }
    }
}
