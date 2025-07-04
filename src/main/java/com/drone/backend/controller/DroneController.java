package com.drone.backend.controller;

import com.drone.backend.dto.DroneRequest;
import com.drone.backend.service.DroneService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/drone")
@RequiredArgsConstructor
public class DroneController {

    private final DroneService droneService;

    // 드론 등록 -> /drone/register
    @PostMapping("/register")
    public ResponseEntity<String> registerDrone(@RequestBody DroneRequest.Register request) {
        droneService.registerDrone(request);
        return ResponseEntity.ok("드론이 등록되었습니다.");
    }
}