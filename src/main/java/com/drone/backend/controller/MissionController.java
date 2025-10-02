package com.drone.backend.controller;

import com.drone.backend.dto.Mission.MissionRes;
import com.drone.backend.service.MissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mission")
public class MissionController {
    private final MissionService missionService;

    @PostMapping("/start")
    public ResponseEntity<MissionRes> startMission(
            @RequestParam("wayId") Long wayId,
            @RequestParam(value = "autoTakeoff", defaultValue = "true") boolean autoTakeoff
    ) {
        MissionRes res = missionService.startMission(wayId, autoTakeoff);
        return ResponseEntity.ok(res);
    }
}