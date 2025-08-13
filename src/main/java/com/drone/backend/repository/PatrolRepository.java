package com.drone.backend.repository;

import com.drone.backend.domain.Patrol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatrolRepository extends JpaRepository<Patrol, Long> {
    List<Patrol> findAllByUser_Id(Long userId);
}
