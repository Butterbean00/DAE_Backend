package com.drone.backend.dto;

import java.util.List;

public record WayPreviewRequest(
        List<Waypoint> waypoints,   // 사용자가 찍은 원본 순서대로
        Options options
) {
    public record Waypoint(Integer seq, double lat, double lng) {}
    public record Options(String profile, Integer samplingMeter) {

        // compact constructor: null이면 기본값으로 치환
        public Options {
            if (profile == null || profile.isBlank()) {
                profile = "foot"; // 기본은 보행
            }
            if (samplingMeter == null || samplingMeter <= 0) {
                samplingMeter = 5; // 기본 샘플링 5m
            }
        }

        // 필요하면 파라미터 없는 생성자도 추가 가능
        public Options() {
            this("foot", 5);
        }
    } // profile: "driving(자동차 경로)"|"foot(보행 경로)"
}