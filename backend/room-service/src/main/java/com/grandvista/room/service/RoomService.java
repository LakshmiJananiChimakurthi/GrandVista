package com.grandvista.room.service;

import com.grandvista.room.entity.Room;
import com.grandvista.room.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Room createRoom(Room room) {

        if (roomRepository.findByRoomNumber(room.getRoomNumber()).isPresent()) {
            throw new RuntimeException("Room number already exists");
        }

        if (room.getCurrentPrice() == null) {
            room.setCurrentPrice(room.getBasePrice());
        }

        if (room.getStatus() == null) {
            room.setStatus("ACTIVE");
        }

        if (room.getAvailable() == null) {
            room.setAvailable(true);
        }

        return roomRepository.save(room);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));
    }

    public Room getRoomByNumber(String roomNumber) {
        return roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(() -> new RuntimeException("Room not found"));
    }

    public List<Room> getRoomsByType(String roomType) {
        return roomRepository.findByRoomType(roomType);
    }

    public List<Room> getAvailableRooms() {
        return roomRepository.findByAvailableTrue();
    }

    public List<Room> getAvailableRoomsByType(String roomType) {
        return roomRepository.findByRoomTypeAndAvailableTrue(roomType);
    }

    public Room updateRoom(Long id, Room updatedRoom) {

        Room existingRoom = getRoomById(id);

        existingRoom.setRoomNumber(updatedRoom.getRoomNumber());
        existingRoom.setRoomType(updatedRoom.getRoomType());
        existingRoom.setBasePrice(updatedRoom.getBasePrice());
        existingRoom.setCurrentPrice(updatedRoom.getCurrentPrice());
        existingRoom.setCapacity(updatedRoom.getCapacity());
        existingRoom.setStatus(updatedRoom.getStatus());
        existingRoom.setAvailable(updatedRoom.getAvailable());

        return roomRepository.save(existingRoom);
    }

    public void deleteRoom(Long id) {

        if (!roomRepository.existsById(id)) {
            throw new RuntimeException("Room not found");
        }

        roomRepository.deleteById(id);
    }

    public Room updateAvailability(Long id, Boolean available) {

        Room room = getRoomById(id);

        room.setAvailable(available);

        return roomRepository.save(room);
    }

    public Room updatePrice(Long id, java.math.BigDecimal newPrice) {

        Room room = getRoomById(id);

        room.setCurrentPrice(newPrice);

        return roomRepository.save(room);
    }
}