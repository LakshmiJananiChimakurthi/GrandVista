package com.grandvista.booking.service;

import com.grandvista.booking.client.PaymentClient;
import com.grandvista.booking.client.RoomClient;
import com.grandvista.booking.entity.Booking;
import com.grandvista.booking.repository.BookingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomClient roomClient;
    private final PaymentClient paymentClient;

    public BookingService(
            BookingRepository bookingRepository,
            RoomClient roomClient,
            PaymentClient paymentClient) {

        this.bookingRepository = bookingRepository;
        this.roomClient = roomClient;
        this.paymentClient = paymentClient;
    }

    @Transactional
    public Booking createBooking(Booking booking) {

        validateDates(
                booking.getCheckInDate(),
                booking.getCheckOutDate()
        );

        if (booking.getRoomId() == null) {
            throw new RuntimeException("Room ID is required");
        }

        if (booking.getUserId() == null) {
            throw new RuntimeException("User ID is required");
        }

        if (booking.getGuests() == null || booking.getGuests() <= 0) {
            throw new RuntimeException(
                    "Number of guests must be greater than zero"
            );
        }

        // Get room information from Room Service
        RoomClient.RoomResponse room =
                roomClient.getRoomById(booking.getRoomId());

        if (room == null) {
            throw new RuntimeException("Room not found");
        }

        if (!Boolean.TRUE.equals(room.getAvailable())) {
            throw new RuntimeException(
                    "Room is currently unavailable"
            );
        }

        if (room.getCapacity() == null) {
            throw new RuntimeException(
                    "Room capacity information is unavailable"
            );
        }

        if (booking.getGuests() > room.getCapacity()) {
            throw new RuntimeException(
                    "Guest count exceeds room capacity of "
                            + room.getCapacity()
            );
        }

        // Check overlapping bookings
        long overlappingBookings =
                bookingRepository.countOverlappingBookings(
                        booking.getRoomId(),
                        booking.getCheckInDate(),
                        booking.getCheckOutDate()
                );

        if (overlappingBookings > 0) {
            throw new RuntimeException(
                    "Room is already booked for the selected dates"
            );
        }

        // Calculate booking amount
        long nights = calculateNights(
                booking.getCheckInDate(),
                booking.getCheckOutDate()
        );

        if (room.getCurrentPrice() == null) {
            throw new RuntimeException(
                    "Room price information is unavailable"
            );
        }

        BigDecimal totalAmount =
                BigDecimal.valueOf(room.getCurrentPrice())
                        .multiply(BigDecimal.valueOf(nights));

        booking.setTotalAmount(totalAmount);
        booking.setStatus("PENDING");

        // Save booking first
        Booking savedBooking =
                bookingRepository.save(booking);

        /*
         * Create payment.
         *
         * The payment service currently simulates
         * successful payment processing.
         */
        PaymentClient.PaymentResponse payment =
                paymentClient.createPayment(
                        savedBooking.getId(),
                        savedBooking.getUserId(),
                        savedBooking.getTotalAmount(),
                        "CARD"
                );

        if (payment == null || payment.getId() == null) {
            throw new RuntimeException(
                    "Payment creation failed"
            );
        }

        // Process payment
        PaymentClient.PaymentResponse processedPayment =
                paymentClient.processPayment(payment.getId());

        if (processedPayment == null) {
            throw new RuntimeException(
                    "Payment processing failed"
            );
        }

        // Confirm booking only after successful payment
        if ("SUCCESS".equals(processedPayment.getStatus())) {

            savedBooking.setStatus("CONFIRMED");

            return bookingRepository.save(savedBooking);
        }

        // Payment failed
        savedBooking.setStatus("CANCELLED");

        bookingRepository.save(savedBooking);

        throw new RuntimeException(
                "Payment failed. Booking has been cancelled."
        );
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));
    }

    public List<Booking> getBookingsByUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> getBookingsByRoom(Long roomId) {
        return bookingRepository.findByRoomId(roomId);
    }

    public List<Booking> getBookingsByStatus(String status) {
        return bookingRepository.findByStatus(status);
    }

    @Transactional
    public Booking confirmBooking(Long id) {

        Booking booking = getBookingById(id);

        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException(
                    "Only pending bookings can be confirmed"
            );
        }

        booking.setStatus("CONFIRMED");

        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking cancelBooking(Long id) {

        Booking booking = getBookingById(id);

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException(
                    "Booking is already cancelled"
            );
        }

        booking.setStatus("CANCELLED");

        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking completeBooking(Long id) {

        Booking booking = getBookingById(id);

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new RuntimeException(
                    "Only confirmed bookings can be completed"
            );
        }

        booking.setStatus("COMPLETED");

        return bookingRepository.save(booking);
    }

    public void deleteBooking(Long id) {

        if (!bookingRepository.existsById(id)) {
            throw new RuntimeException("Booking not found");
        }

        bookingRepository.deleteById(id);
    }

    private void validateDates(
            LocalDate checkInDate,
            LocalDate checkOutDate) {

        if (checkInDate == null || checkOutDate == null) {
            throw new RuntimeException(
                    "Check-in and check-out dates are required"
            );
        }

        if (!checkOutDate.isAfter(checkInDate)) {
            throw new RuntimeException(
                    "Check-out date must be after check-in date"
            );
        }
    }

    public long calculateNights(
            LocalDate checkInDate,
            LocalDate checkOutDate) {

        validateDates(checkInDate, checkOutDate);

        return ChronoUnit.DAYS.between(
                checkInDate,
                checkOutDate
        );
    }
}