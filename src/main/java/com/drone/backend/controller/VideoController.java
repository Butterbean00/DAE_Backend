package com.drone.backend.controller;

import com.drone.backend.config.JwtUtil;
import com.drone.backend.dto.VideoRequest;
import com.drone.backend.service.FastApiService;
import com.drone.backend.service.VideoService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@RestController
@RequestMapping("/videos")
@RequiredArgsConstructor
@Slf4j
public class VideoController {

    private final JwtUtil jwtUtil;
    private final VideoService videoService;
    private final FastApiService fastApiService;
    private final SimpMessagingTemplate messagingTemplate;

    /** 순찰 시작: 비디오 row 생성 (videoUrl, endTime 없이) */
    @PostMapping("/createVideo")
    public ResponseEntity<Long> createVideo(HttpServletRequest request,
                                            @RequestBody VideoRequest.Create body) {
        Long userId = jwtUtil.getId(jwtUtil.extractTokenFromRequest(request));

        // ✅ 비디오 생성
        Long videoId = videoService.createVideo(userId, body);

        try {
            // ✅ patrolId를 기반으로 droneId를 가져와 FastAPI에 전달
            Long droneId = videoService.findDroneIdByPatrol(body.getPatrolId());

            fastApiService.registerMission(droneId, videoId);
            log.info("✅ FastAPI mission 등록 성공: droneId={}, videoId={}", droneId, videoId);
        } catch (Exception e) {
            log.error("⚠️ FastAPI mission 등록 실패: {}", e.getMessage());
        }

        return ResponseEntity.ok(videoId);
    }

    /** FastAPI → 영상 준비됨 알림 */
    @PostMapping("/ready")
    public ResponseEntity<String> onVideoReady(@RequestBody VideoRequest.Ready req) {
        log.info("🎥 [READY] videoId={}, path={}", req.getVideoId(), req.getPath());
        messagingTemplate.convertAndSend("/topic/anomaly", req); // 프론트 즉시 알림
        return ResponseEntity.ok("Notified to frontend");
    }

    /** 순찰 종료: 업로드 완료 정보로 비디오 row 업데이트 */
    @PutMapping("/{videoId}")
    public ResponseEntity<Void> updateVideo(@PathVariable Long videoId,
                                            @RequestBody VideoRequest.Update request) {
        videoService.updateVideo(videoId, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{videoId}")
    public ResponseEntity<?> deleteVideo(@PathVariable Long videoId,
                                         HttpServletRequest request) {
        String token = jwtUtil.extractTokenFromRequest(request);
        Long userId = jwtUtil.getId(token);

        videoService.deleteVideo(videoId, userId);
        return ResponseEntity.noContent().build(); // 204
    }
}
