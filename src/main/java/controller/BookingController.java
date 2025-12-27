package com.aviation.airline_system.controller;

import com.aviation.airline_system.model.Booking;
import com.aviation.airline_system.model.Flight;
import com.aviation.airline_system.model.Aircraft;
import com.aviation.airline_system.repository.BookingRepository;
import com.aviation.airline_system.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FlightRepository flightRepository;

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        Optional<Booking> booking = bookingRepository.findById(id);
        return booking.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Booking createBooking(@RequestBody Booking booking) {
        return bookingRepository.save(booking);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Booking> updateBooking(@PathVariable Long id, @RequestBody Booking bookingDetails) {
        Optional<Booking> optionalBooking = bookingRepository.findById(id);
        if (optionalBooking.isPresent()) {
            Booking booking = optionalBooking.get();
            booking.setFlight(bookingDetails.getFlight());
            booking.setPassenger(bookingDetails.getPassenger());
            booking.setSeatNumber(bookingDetails.getSeatNumber());
            booking.setBookingTime(bookingDetails.getBookingTime());
            booking.setStatus(bookingDetails.getStatus());
            return ResponseEntity.ok(bookingRepository.save(booking));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        if (bookingRepository.existsById(id)) {
            bookingRepository.deleteById(id);
            return ResponseEntity.ok().body("Бронирование удалено");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Бизнес-операция 2: Бронирование билета с проверкой мест
    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody Booking booking) {
        try {
            // Проверяем доступность мест
            Flight flight = flightRepository.findById(booking.getFlight().getId())
                    .orElseThrow(() -> new RuntimeException("Рейс не найден"));

            Aircraft aircraft = flight.getAircraft();
            int bookedSeats = bookingRepository.countByFlightId(flight.getId());

            if (bookedSeats >= aircraft.getCapacity()) {
                return ResponseEntity.badRequest().body("Нет свободных мест на рейсе");
            }

            // Сохраняем бронирование
            booking.setStatus("CONFIRMED");
            booking.setBookingTime(LocalDateTime.now().toString());
            Booking savedBooking = bookingRepository.save(booking);

            return ResponseEntity.ok(savedBooking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка бронирования: " + e.getMessage());
        }
    }

    // Бизнес-операция 3: Отмена бронирования
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        try {
            Booking booking = bookingRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Бронирование не найдено"));

            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);

            return ResponseEntity.ok("Бронирование отменено");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка отмены: " + e.getMessage());
        }
    }

    // Бизнес-операция 4: Получение бронирований пассажира
    @GetMapping("/passenger/{passengerId}")
    public List<Booking> getPassengerBookings(@PathVariable Long passengerId) {
        return bookingRepository.findByPassengerId(passengerId);
    }
}