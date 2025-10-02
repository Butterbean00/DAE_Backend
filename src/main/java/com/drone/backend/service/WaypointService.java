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

        Double lastElevation = null; // 직전 포인트 고도 캐시(없으면 0.0 사용)

        int idx = 0;
        for (WaypointRequest req : requestList) {
            idx++;
            Double groundAltitude = elevationService.getElevation(req.getLatitude(), req.getLongitude());

            System.out.printf("[WP #%d] step=%s, lat=%.7f, lon=%.7f, elev=%s%n",
                    idx, req.getStep(), req.getLatitude(), req.getLongitude(), String.valueOf(groundAltitude));

            // ★ 고도 API 실패(null)여도 저장되도록 기본값 대입
            if (groundAltitude == null) {
                groundAltitude = (lastElevation != null) ? lastElevation : 0.0; // 원하는 기본값
                System.out.println("  >> elevation null → fallback=" + groundAltitude);
            }

            // flight/target 고도 정책: 여기서는 지상+50m 고정
            double flightAltitude = 50.0;
            double targetAltitude = groundAltitude + 50.0;

            Waypoint wp = Waypoint.builder()
                    .way(way)
                    .step(req.getStep())
                    .latitude(req.getLatitude())
                    .longitude(req.getLongitude())
                    .address(req.getAddress())
                    .groundAltitude(groundAltitude)
                    .flightAltitude(flightAltitude)
                    .targetAltitude(targetAltitude)
                    .build();

            waypointRepository.save(wp);
            lastElevation = groundAltitude;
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
