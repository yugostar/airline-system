package com.aviation.airline_system.repository;

import com.aviation.airline_system.model.Airport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AirportRepository extends JpaRepository<Airport, Long> {
}