package com.drone.backend.repository;

import com.drone.backend.domain.Drone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

import java.util.List;

public interface DroneRepository extends JpaRepository<Drone, Long> {
    boolean existsByDroneName(String droneName);
    boolean existsByDroneNumber(String droneNumber);

    List<Drone> findByUser(Long user);
    Optional<Drone> findByDroneId(Long droneId);
}

