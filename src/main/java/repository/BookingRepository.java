package com.aviation.airline_system.repository;

import com.aviation.airline_system.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByFlightId(Long flightId);
    List<Booking> findByPassengerId(Long passengerId);
    int countByFlightId(Long flightId);
}