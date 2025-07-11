package com.drone.backend.service;

import com.drone.backend.domain.Way;
import com.drone.backend.repository.WayRepository;
import com.drone.backend.domain.Waypoint;
import com.drone.backend.repository.WaypointRepository;
import com.drone.backend.dto.WaypointRequest;
import com.drone.backend.dto.WaypointResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WaypointService {

    private final WaypointRepository waypointRepository;
    private final WayRepository wayRepository;
    private final ElevationService elevationService;

    // 경로 포인트 등록
    public void registerWaypointList(Long wayId, List<WaypointRequest> requestList, Long userId) {
        Way way = wayRepository.findById(wayId)
                .orElseThrow(() -> new RuntimeException("해당 Way 없음"));

        for (WaypointRequest req : requestList) {
            Double groundAltitude = elevationService.getElevation(req.getLatitude(), req.getLongitude());
            if (groundAltitude == null) continue;

            Waypoint wp = Waypoint.builder()
                    .way(way)
                    .step(req.getStep())
                    .latitude(req.getLatitude())
                    .longitude(req.getLongitude())
                    .address(req.getAddress())
                    .groundAltitude(groundAltitude)
                    .flightAltitude(50.0)
                    .targetAltitude(groundAltitude + 50.0)
                    .build();

            waypointRepository.save(wp);
        }
    }

    // 경로 포인트 조회
    public List<WaypointResponse> getWaypointsByWayId(Long wayId) {
        List<Waypoint> waypointList = waypointRepository.findByWay_WayIdOrderByStepAsc(wayId);
        return waypointList.stream()
                .map(wp -> new WaypointResponse(
                        wp.getStep(),
                        wp.getLatitude(),
                        wp.getLongitude(),
                        wp.getAddress()
                )).collect(Collectors.toList());
    }

    // 소유자 확인 메서드
    public boolean isWayOwnedByUser(Long wayId, Long userId) {
        return wayRepository.findById(wayId)
                .map(way -> way.getUser().getId().equals(userId))
                .orElse(false);
    }
}
