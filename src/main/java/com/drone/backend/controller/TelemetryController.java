package com.drone.backend.controller;

import com.drone.backend.dto.ConnectionResponse;
import com.drone.backend.dto.Telemetry;
import com.drone.backend.service.TelemetryService;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/telemetry")
@RequiredArgsConstructor
public class TelemetryController {

    private final TelemetryService telemetryService;

    @PostMapping
    public ResponseEntity<ConnectionResponse> receiveTelemetry(@RequestBody Telemetry telemetry) {
        // 값 출력 -> 나중에 이거 주석하면 연결은 돼도 출력 안하게 할 수 있음
        System.out.println("📡 받은 데이터: " + telemetry);

        if (telemetry.gps() != null) {
            System.out.println("ID: " + telemetry.sysid());
            System.out.println("위도: " + telemetry.gps().lat_deg());
            System.out.println("경도: " + telemetry.gps().lon_deg());
        }

        if (telemetry.battery() != null) {
            System.out.println("배터리 잔량: " + telemetry.battery().remaining_percent());
        }

        ConnectionResponse res = telemetryService.verifyAndRespond(telemetry);
        return ResponseEntity.ok(res);
    }
}