package com.aviation.airline_system.controller;

import com.aviation.airline_system.model.Flight;
import com.aviation.airline_system.repository.FlightRepository;
import com.aviation.airline_system.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Flight> getFlightById(@PathVariable Long id) {
        Optional<Flight> flight = flightRepository.findById(id);
        return flight.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Flight createFlight(@RequestBody Flight flight) {
        return flightRepository.save(flight);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Flight> updateFlight(@PathVariable Long id, @RequestBody Flight flightDetails) {
        Optional<Flight> optionalFlight = flightRepository.findById(id);
        if (optionalFlight.isPresent()) {
            Flight flight = optionalFlight.get();
            flight.setFlightNumber(flightDetails.getFlightNumber());
            flight.setDepartureTime(flightDetails.getDepartureTime());
            flight.setArrivalTime(flightDetails.getArrivalTime());
            flight.setAircraft(flightDetails.getAircraft());
            flight.setDepartureAirport(flightDetails.getDepartureAirport());
            flight.setArrivalAirport(flightDetails.getArrivalAirport());
            flight.setStatus(flightDetails.getStatus());
            return ResponseEntity.ok(flightRepository.save(flight));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFlight(@PathVariable Long id) {
        if (flightRepository.existsById(id)) {
            flightRepository.deleteById(id);
            return ResponseEntity.ok().body("Рейс удалён");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Бизнес-операция 1: Поиск рейсов между аэропортами
    @GetMapping("/search")
    public List<Flight> searchFlights(@RequestParam Long departureId,
                                      @RequestParam Long arrivalId) {
        return flightRepository.findByDepartureAirportIdAndArrivalAirportId(departureId, arrivalId);
    }

    // Бизнес-операция 5: Проверка загруженности рейса
    @GetMapping("/{id}/load")
    public ResponseEntity<?> getFlightLoad(@PathVariable Long id) {
        try {
            Flight flight = flightRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Рейс не найден"));

            int bookedSeats = bookingRepository.countByFlightId(id);
            int capacity = flight.getAircraft().getCapacity();
            double loadPercentage = (bookedSeats * 100.0) / capacity;

            Map<String, Object> response = new HashMap<>();
            response.put("flightNumber", flight.getFlightNumber());
            response.put("bookedSeats", bookedSeats);
            response.put("capacity", capacity);
            response.put("loadPercentage", Math.round(loadPercentage));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
}