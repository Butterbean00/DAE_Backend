package com.drone.backend.controller;

import com.drone.backend.config.JwtUtil;
import com.drone.backend.dto.WayRequest;
import com.drone.backend.dto.WayResponse;
import com.drone.backend.service.WayService;
import com.drone.backend.domain.Way;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.HashMap;
import java.util.Map;



@RestController
@RequestMapping("/ways")
@RequiredArgsConstructor

public class WayController {

    private final WayService wayService;
    private final JwtUtil jwtUtil;

    // 경로 등록 -> /ways/way-register
    @PostMapping("/way-register")
    public ResponseEntity<Map<String, Object>> registerWay(
            @RequestBody WayRequest.WayRegister requestDto,
            HttpServletRequest request) {

        String token = jwtUtil.extractTokenFromRequest(request);
        Map<String, Object> response = new HashMap<>();

        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token);
            Long wayId = wayService.registerWay(requestDto, userId);

            response.put("success", true);
            response.put("wayId", wayId);
            response.put("message", "경로가 성공적으로 등록되었습니다.");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("wayId", null);
            response.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);
        }
    }

    // 경로 이름 중복 확인 -> /ways/check-wayName
    @GetMapping("/check-wayName")
    public ResponseEntity<Boolean> checkWayNameDuplicate(@RequestParam String wayName,
                                                         HttpServletRequest request) {
        String token = jwtUtil.extractTokenFromRequest(request);
        if (token == null || !jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(false);
        }
        Long userId = jwtUtil.getId(token);
        boolean exists = wayService.isWayNameDuplicateForUser(wayName, userId);
        return ResponseEntity.ok(exists);
    }

    // 경로 조회 -> ways/way-search
    @GetMapping("/way-search")
    public ResponseEntity<?> getMyWays(HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest);
        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token);
            return ResponseEntity.ok(wayService.getWaysByUserId(userId));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
    }

    // 특정 경로 조회 -> ways/{wayId}
    @GetMapping("/{wayId}")
    public ResponseEntity<?> getWay(
            @PathVariable Long wayId,
            HttpServletRequest httpRequest) {
        String token = jwtUtil.extractTokenFromRequest(httpRequest);

        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getId(token);

            Way way = wayService.getWayDetailByIdAndUserId(wayId, userId);
            WayResponse.WayDetailSearch response = new WayResponse.WayDetailSearch(
                    way.getWayName(),
                    way.getWayComment()
            );

            return ResponseEntity.ok(response);

        }else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
    }

    // (특정) 경로 삭제 -> ways/{wayId}
    @DeleteMapping("/{wayId}")
    public ResponseEntity<?> deleteWay(
            @PathVariable Long wayId,
            HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest);
        if (token == null || !jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        Long userId = jwtUtil.getId(token);
        boolean deleted = wayService.deleteWay(wayId, userId);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("해당 경로에 대한 삭제 권한이 없습니다.");
        }

        return ResponseEntity.ok("경로가 삭제되었습니다.");
    }
}
