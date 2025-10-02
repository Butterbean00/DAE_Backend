package com.drone.backend.repository;

import com.drone.backend.domain.Drone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface DroneRepository extends JpaRepository<Drone, Long> {
    boolean existsByDroneNumber(String droneNumber);
    boolean existsByDroneNameAndUserId(String droneName, Long userId);

    List<Drone> findByUser_Id(Long user);
    Optional<Drone> findByDroneId(Long droneId);

    Optional<Drone> findByDroneNumber(String droneNumber);
}

