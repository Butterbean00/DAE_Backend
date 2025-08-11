package com.drone.backend.controller;

import com.drone.backend.config.JwtUtil;
import com.drone.backend.dto.VideoRequest;
import com.drone.backend.service.VideoService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/videos")
@RequiredArgsConstructor
public class VideoController {

    private final JwtUtil jwtUtil;
    private final VideoService videoService;

    /** 순찰 시작: 비디오 row 생성 (videoUrl, endTime 없이) */
    @PostMapping("/createVideo")
    public ResponseEntity<Long> createVideo(HttpServletRequest request,
                                            @RequestBody VideoRequest.Create body) {
        Long userId = jwtUtil.getId(jwtUtil.extractTokenFromRequest(request));
        // 서비스에서: patrol이 userId의 소유인지 검증 후 생성
        Long videoId = videoService.createVideo(userId, body);
        return ResponseEntity.ok(videoId);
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
