package com.drone.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/test-media")
public class TestMediaController {

    @Value("${app.video.storage-dir}")
    private String storageDir;

    public record TestMediaResp(String id, String resultText, String videoUrl) {}

    // 프론트: GET /api/test-media?file=demo.mp4  (파일명 지정 없으면 demo.mp4 사용)
    @GetMapping
    public ResponseEntity<TestMediaResp> get(
            @RequestParam(name="file", required=false) String fileName,
            HttpServletRequest http
    ) {
        String fn = (StringUtils.hasText(fileName) ? fileName : "7-2_cam01_assault01_place04_day_summer_person2_kicking_seg8.mp4");
        Path path = Path.of(storageDir, fn);
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        // 예시 결과 문자열(고정/더미)
        String result = "A person who is wearing white shirt and blue pants is kicking a person who is wearing white shirt and black pants.";

        String base = resolveBaseUrl(http);
        String videoUrl = base + "/media/" + fn;

        return ResponseEntity.ok(new TestMediaResp("test", result, videoUrl));
    }

    private String resolveBaseUrl(HttpServletRequest http) {
        // Ingress/프록시 뒤에서 올바른 절대 URL 생성
        String scheme = http.getHeader("X-Forwarded-Proto");
        String host   = http.getHeader("X-Forwarded-Host");
        if (scheme != null && host != null) return scheme + "://" + host;

        int port = http.getServerPort();
        boolean defaultPort = (port == 80 || port == 443);
        return http.getScheme() + "://" + http.getServerName() + (defaultPort ? "" : ":" + port);
    }
}