package com.drone.backend.repository;

import com.drone.backend.domain.Drone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DroneRepository extends JpaRepository<Drone, Long> {
    // 나중에 조회하는거 여기다 만드는거 같은디
    boolean existsByDroneName(String droneName);
    boolean existsByDroneNumber(String droneNumber);
}

