package com.drone.backend.service;

import com.drone.backend.domain.Drone;
import com.drone.backend.dto.ConnectionResponse;
import com.drone.backend.dto.Telemetry;
import com.drone.backend.repository.DroneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelemetryService {

    private final DroneRepository droneRepository;

    public ConnectionResponse verifyAndRespond(Telemetry telemetry) {
        if (telemetry == null || telemetry.sysid() == null) {
            return new ConnectionResponse(false, null, null, "sysid가 없습니다.",
                    null, null, null);
        }

        String incoming = String.valueOf(telemetry.sysid()).trim();

        Double lat = telemetry.gps() != null ? telemetry.gps().lat_deg() : null;
        Double lon = telemetry.gps() != null ? telemetry.gps().lon_deg() : null;
        Double battery = telemetry.battery() != null ? telemetry.battery().remaining_percent() : null;

        return droneRepository.findByDroneNumber(incoming)
                .map(d -> new ConnectionResponse(true, d.getDroneId(), d.getDroneNumber(),
                        "연결 완료", lat, lon, battery))
                .orElseGet(() -> new ConnectionResponse(false, null, incoming,
                        "등록되지 않은 드론(sysid)입니다.", lat, lon, battery));
    }
}