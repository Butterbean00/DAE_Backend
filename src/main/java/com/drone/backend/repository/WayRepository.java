package com.drone.backend.repository;

import com.drone.backend.domain.Way;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;


public interface WayRepository extends JpaRepository<Way, Long> {
    boolean existsByWayNameAndUserId(String wayName, Long userId);

    List<Way> findByUser_Id(Long user);
    Optional<Way> findByWayId(Long wayId);

}