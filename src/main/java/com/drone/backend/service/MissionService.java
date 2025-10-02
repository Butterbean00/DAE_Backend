package com.drone.backend.service;

import com.drone.backend.domain.Waypoint;
import com.drone.backend.dto.Mission.*;
import com.drone.backend.repository.WaypointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MissionService {
    private final WaypointRepository waypointRepository;

    @Qualifier("jetsonClient")
    private final WebClient jetsonClient;

    public MissionRes startMission(Long wayId, boolean autoTakeoff) {
        List<Waypoint> entities = waypointRepository.findByWay_WayIdOrderByStepAsc(wayId);
        if (entities.isEmpty()) {
            throw new IllegalArgumentException("No waypoints for wayId=" + wayId);
        }

        List<WaypointDto> wps = entities.stream()
                .map(e -> new WaypointDto(
                        e.getStep().intValue(),
                        e.getLatitude(),
                        e.getLongitude(),
                        e.getFlightAltitude()
                ))
                .toList();

        MissionReq req = new MissionReq(wps, autoTakeoff);

        return jetsonClient.post()
                .uri("/mission/start")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(MissionRes.class)
                .block();
    }
}