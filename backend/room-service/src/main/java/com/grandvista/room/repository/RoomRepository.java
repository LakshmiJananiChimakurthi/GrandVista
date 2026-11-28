package com.grandvista.room.repository;

import com.grandvista.room.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    Optional<Room> findByRoomNumber(String roomNumber);

    List<Room> findByRoomType(String roomType);

    List<Room> findByAvailableTrue();

    List<Room> findByRoomTypeAndAvailableTrue(String roomType);
}