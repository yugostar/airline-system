package com.aviation.airline_system.repository;

import com.aviation.airline_system.model.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {
}