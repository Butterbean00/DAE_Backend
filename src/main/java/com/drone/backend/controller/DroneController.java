package com.drone.backend.controller;


import com.drone.backend.dto.DroneRequest;
import com.drone.backend.service.DroneService;
import com.drone.backend.dto.DroneResponse;
import com.drone.backend.domain.Drone;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.drone.backend.config.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/drone")
@RequiredArgsConstructor
@Slf4j
public class DroneController {

    private final DroneService droneService;
    private final JwtUtil jwtUtil;

    // 드론 등록 -> /drone/register
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> registerDrone(
            @ModelAttribute DroneRequest.Register request,
            HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest); // 쿠키 or 헤더에서 토큰 추출
        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token); // 토큰에서 사용자 ID 추출
            droneService.registerDrone(request, userId);
            return ResponseEntity.ok("드론이 등록되었습니다.");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
    }

    // 드론 이름 중복 확인 -> /drone/check-droneName
    @GetMapping("/check-droneName")
    public boolean checkDroneNameDuplicate(@RequestParam String droneName,
                                           @RequestParam Long userId) {
        return droneService.isDroneNameDuplicateForUser(droneName, userId);
    }

    // 드론 번호 중복 확인 -> /drone/check-droneNumber
    @GetMapping("/check-droneNumber")
    public boolean checkDroneNumberDuplicate(@RequestParam String droneNumber) {
        return droneService.isDroneNumberDuplicate(droneNumber);
    }

    // 드론 조회 -> /drone/search
    @GetMapping("/search")
    public ResponseEntity<?> getMyDrones(HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest);
        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token);
            return ResponseEntity.ok(droneService.getDronesByUserId(userId));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
    }

    // 특정 드론 조회 -> /drones/{droneId}
    @GetMapping("/{droneId}")
    public ResponseEntity<?> getDroneDetail(
            @PathVariable Long droneId,
            HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest);

        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token);

            Drone drone = droneService.getDroneDetailByIdAndUserId(droneId, userId);
            DroneResponse.DetailSearch response = new DroneResponse.DetailSearch(
                    drone.getDroneName(),
                    drone.getDroneImage(),
                    drone.getDroneNumber(),
                    drone.getDroneCheckdate()
            );

            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

    }

    // 특정 드론 수정 -> drones/{droneId}
    @PatchMapping("/{droneId}")
    public ResponseEntity<?> updateDrone(
            @PathVariable Long droneId,
            @RequestBody DroneRequest.Update droneUpdate,
            HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest);

        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token);

            droneService.updateDroneInfo(droneId, userId, droneUpdate);
            return ResponseEntity.ok("드론 정보가 수정되었습니다.");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
    }

    // 특정 드론 삭제 -> /drone/{droneId}
    @DeleteMapping("/{droneId}")
    public ResponseEntity<?> deleteDrone(
            @PathVariable Long droneId,
            HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest);

        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token);

            try {
                droneService.deleteDrone(droneId, userId);
                return ResponseEntity.ok("드론이 삭제되었습니다.");
            } catch (RuntimeException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
    }


}