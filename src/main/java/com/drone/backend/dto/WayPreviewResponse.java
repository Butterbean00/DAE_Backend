package com.drone.backend.dto;

import java.util.List;
import java.util.Map;

public record WayPreviewResponse(
        List<LatLngSeq> pathPoints,          // 드론이 실제 따라갈 모든 점(등간격 샘플링 결과)
        Map<String,Object> routeGeoJson,     // 미리보기용 LineString (lon,lat 좌표계)
        List<LatLngSeq> originalWaypoints    // 사용자가 찍은 원본(참고용)
) {
    public record LatLngSeq(int seq, double lat, double lng) {}
}
