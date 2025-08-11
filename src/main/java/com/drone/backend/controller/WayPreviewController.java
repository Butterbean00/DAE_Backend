package com.drone.backend.controller;

import com.drone.backend.service.WayService;
import com.drone.backend.dto.WayPreviewRequest;
import com.drone.backend.dto.WayPreviewResponse;
import com.drone.backend.service.WayPreviewService;
import lombok.*;
import com.drone.backend.config.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ways")
@RequiredArgsConstructor
public class WayPreviewController {

    private final WayService wayService;
    private final WayPreviewService wayPreviewService;
    private final JwtUtil jwtUtil;

    // 로그인(유효 JWT) 필수: /ways/way-preview
    @PostMapping("/{wayId}/way-preview")
    public ResponseEntity<?> preview(@PathVariable Long wayId,
                                     @RequestBody WayPreviewRequest req,
                                     HttpServletRequest httpRequest) {

        String token = jwtUtil.extractTokenFromRequest(httpRequest);
        if (token == null || !jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        Long userId = jwtUtil.getId(token);

        // 선택: wayId 권한 확인
        if (!wayService.isWayOwnedByUser(wayId, userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("접근 권한이 없습니다.");
        }

        WayPreviewResponse resp = wayPreviewService.buildPreview(req);

        // Long userId = jwtUtil.getId(token);
        // WayPreviewResponse resp = wayPreviewService.buildPreview(req, userId);

        return ResponseEntity.ok(resp);
    }
}
