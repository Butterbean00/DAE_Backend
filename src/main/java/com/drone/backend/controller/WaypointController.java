package com.drone.backend.controller;

import com.drone.backend.dto.WaypointRequest;
import com.drone.backend.dto.WaypointResponse;
import com.drone.backend.service.WaypointService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.drone.backend.config.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/waypoints")
public class WaypointController {

    private final WaypointService waypointService;
    private final JwtUtil jwtUtil;

    // 경로 포인트 등록 -> /waypoints/{wayId}
    @PostMapping("/{wayId}")
    public ResponseEntity<String> registerWaypoints(
            @PathVariable Long wayId,
            @RequestBody List<WaypointRequest> requestList,
            HttpServletRequest httpRequest
    ) {
        String token = jwtUtil.extractTokenFromRequest(httpRequest);
        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token);

            waypointService.registerWaypointList(wayId, requestList, userId);
            return ResponseEntity.ok("경로 저장 완료");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
    }

    // 경로 포인트 조회 -> /waypoints/{wayId}
    @GetMapping("/{wayId}")
    public ResponseEntity<?> getWaypoints(
            @PathVariable Long wayId,
            HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest);
        if (token == null || !jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        Long userId = jwtUtil.getId(token);
        boolean isOwnedByUser = waypointService.isWayOwnedByUser(wayId, userId);
        if (!isOwnedByUser) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("접근 권한이 없습니다.");
        }

        List<WaypointResponse> result = waypointService.getWaypointsByWayId(wayId);
        return ResponseEntity.ok(result);
    }
}