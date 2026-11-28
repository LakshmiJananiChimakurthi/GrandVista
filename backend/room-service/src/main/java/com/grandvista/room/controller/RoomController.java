package com.grandvista.room.controller;

import com.grandvista.room.entity.Room;
import com.grandvista.room.service.RoomService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // Create a new room
    @PostMapping
    public ResponseEntity<Room> createRoom(@RequestBody Room room) {
        return ResponseEntity.ok(roomService.createRoom(room));
    }

    // Get all rooms
    @GetMapping
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    // Get room by ID
    @GetMapping("/{id}")
    public ResponseEntity<Room> getRoomById(@PathVariable Long id) {
        return ResponseEntity.ok(roomService.getRoomById(id));
    }

    // Get room by room number
    @GetMapping("/number/{roomNumber}")
    public ResponseEntity<Room> getRoomByNumber(
            @PathVariable String roomNumber) {

        return ResponseEntity.ok(
                roomService.getRoomByNumber(roomNumber)
        );
    }

    // Get rooms by type
    @GetMapping("/type/{roomType}")
    public ResponseEntity<List<Room>> getRoomsByType(
            @PathVariable String roomType) {

        return ResponseEntity.ok(
                roomService.getRoomsByType(roomType)
        );
    }

    // Get all available rooms
    @GetMapping("/available")
    public ResponseEntity<List<Room>> getAvailableRooms() {
        return ResponseEntity.ok(
                roomService.getAvailableRooms()
        );
    }

    // Get available rooms by type
    @GetMapping("/available/{roomType}")
    public ResponseEntity<List<Room>> getAvailableRoomsByType(
            @PathVariable String roomType) {

        return ResponseEntity.ok(
                roomService.getAvailableRoomsByType(roomType)
        );
    }

    // Update room
    @PutMapping("/{id}")
    public ResponseEntity<Room> updateRoom(
            @PathVariable Long id,
            @RequestBody Room room) {

        return ResponseEntity.ok(
                roomService.updateRoom(id, room)
        );
    }

    // Delete room
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(
            @PathVariable Long id) {

        roomService.deleteRoom(id);

        return ResponseEntity.noContent().build();
    }

    // Update room availability
    @PatchMapping("/{id}/availability")
    public ResponseEntity<Room> updateAvailability(
            @PathVariable Long id,
            @RequestParam Boolean available) {

        return ResponseEntity.ok(
                roomService.updateAvailability(id, available)
        );
    }

    // Update room price
    @PatchMapping("/{id}/price")
    public ResponseEntity<Room> updatePrice(
            @PathVariable Long id,
            @RequestParam BigDecimal price) {

        return ResponseEntity.ok(
                roomService.updatePrice(id, price)
        );
    }
}