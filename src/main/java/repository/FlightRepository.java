package com.aviation.airline_system.repository;

import com.aviation.airline_system.model.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    List<Flight> findByDepartureAirportIdAndArrivalAirportId(Long departureId, Long arrivalId);
}