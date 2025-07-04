package com.drone.backend.service;

import com.drone.backend.domain.Drone;
import com.drone.backend.dto.DroneRequest;
import com.drone.backend.repository.DroneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor

public class DroneService {

    private final DroneRepository droneRepository;

    // 드론 등록
    public void registerDrone(DroneRequest.Register request) {
        // 드론 이름 중복 검사
        if (droneRepository.existsByDroneName(request.getDroneName())) {
            throw new IllegalArgumentException("이미 존재하는 드론 이름입니다.");
        }

        // 드론 번호 중복 검사
        if (droneRepository.existsByDroneNumber(request.getDroneNumber())) {
            throw new IllegalArgumentException("이미 존재하는 드론 번호입니다.");
        }

        Drone drone = Drone.builder()
                .userId(Long.parseLong(request.getUserId()))
                .droneName(request.getDroneName())
                .droneNumber(request.getDroneNumber())
                .droneImage(request.getDroneImage())
                // .droneCheckdate(LocalDateTime.parse(request.getDroneCheckdate()))
                .droneCheckdate(
                        request.getDroneCheckdate() != null && !request.getDroneCheckdate().isBlank()
                                ? LocalDateTime.parse(request.getDroneCheckdate())
                                : null
                )
                .build();

        droneRepository.save(drone);
    }
}
