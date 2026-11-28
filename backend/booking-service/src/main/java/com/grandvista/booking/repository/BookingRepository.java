package com.grandvista.booking.repository;

import com.grandvista.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    List<Booking> findByRoomId(Long roomId);

    List<Booking> findByStatus(String status);

    @Query("""
        SELECT COUNT(b)
        FROM Booking b
        WHERE b.roomId = :roomId
        AND b.status IN ('PENDING', 'CONFIRMED')
        AND b.checkInDate < :checkOutDate
        AND b.checkOutDate > :checkInDate
    """)
    long countOverlappingBookings(
            @Param("roomId") Long roomId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate
    );
}