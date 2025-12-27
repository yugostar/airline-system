package com.aviation.airline_system.repository;

import com.aviation.airline_system.model.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AircraftRepository extends JpaRepository<Aircraft, Long> {
}