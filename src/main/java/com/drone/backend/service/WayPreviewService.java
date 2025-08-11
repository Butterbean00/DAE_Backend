package com.drone.backend.service;

import com.drone.backend.dto.WayPreviewRequest;
import com.drone.backend.dto.WayPreviewResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WayPreviewService {

    private final WebClient osrmClient;     // OSRM용 WebClient (Config 아래 참고)
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * 사용자가 입력한 웨이포인트들과 설정해둔 보행길, 5m 간격으로 드론이 실제로 따라갈 보행길 기준 촘촘한 포인트들을 반환
     * -
     * [ 처리 ]
     * 1. 웨이포인트가 2개 이상이여야함 ( 무조건 출발 지점, 도착 지점은 있어야함 )
     * 2. OSRM 호출해 -> 보행길 기준 경로 획득
     * 3. 경로의 좌표 추출
     * 4. 샘플링 간격을 기준으로 포인트 뽑기
     * 5. 각 포인트에 순서 부여
     * -
     * [ 출력 ]
     * pathPoint : 드론이 실제 따라갈 경로 ( 보행길 기준, 샘플링 기준(5m) 포인트들 )
     * routeGeoJson : 엔진이 계산한 원본 LineString : 그냥 시각화 편하게 선만 있음
     * originalWayPoints : 사용자가 원래 찍었던 웨이포인트
     *
     */
    public WayPreviewResponse buildPreview(WayPreviewRequest req) {
        // 1) 입력 검증
        if (req.waypoints() == null || req.waypoints().size() < 2) {
            throw new IllegalArgumentException("웨이포인트는 최소 2개 이상이어야 합니다.");
        }

        String profile = Optional.ofNullable(req.options())
                .map(WayPreviewRequest.Options::profile)
                .orElse("driving");
        int sampling = Optional.ofNullable(req.options())
                .map(WayPreviewRequest.Options::samplingMeter)
                .orElse(20); // 등간격 m

        // 2) OSRM 요청: /route/v1/{profile}/{lon,lat;lon,lat...}?geometries=geojson&overview=full
        String coords = req.waypoints().stream()
                .map(p -> p.lng() + "," + p.lat()) // OSRM은 (lon,lat) 순서!
                .collect(Collectors.joining(";"));

        String uri = String.format("/route/v1/%s/%s?geometries=geojson&overview=full", profile, coords);

        String json = osrmClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = mapper.readTree(json);
            String code = root.path("code").asText();
            if (!"Ok".equalsIgnoreCase(code)) {
                throw new IllegalStateException("OSRM routing failed: " + code);
            }

            // routes[0].geometry = GeoJSON LineString
            JsonNode route0 = root.path("routes").get(0);
            JsonNode geometry = route0.path("geometry");
            if (!"LineString".equals(geometry.path("type").asText())) {
                throw new IllegalStateException("Unexpected geometry type: " + geometry.path("type").asText());
            }

            // 3) LineString 좌표 추출 (OSRM GeoJSON은 [lon, lat])
            List<double[]> lineLonLat = new ArrayList<>();
            for (JsonNode c : geometry.path("coordinates")) {
                double lon = c.get(0).asDouble();
                double lat = c.get(1).asDouble();
                lineLonLat.add(new double[]{lon, lat});
            }

            // 4) 등간격 샘플링 (m 단위). lat/lng로 변환 시 주의: 내부 계산은 lon/lat로 했지만 최종 응답은 lat/lng.
            List<double[]> sampled = resamplePolylineByMeters(lineLonLat, sampling);

            // 5) seq 부여 해서 응답 구성
            List<WayPreviewResponse.LatLngSeq> pathPoints = new ArrayList<>();
            for (int i = 0; i < sampled.size(); i++) {
                double[] p = sampled.get(i);
                pathPoints.add(new WayPreviewResponse.LatLngSeq(i, p[1], p[0])); // [lon,lat] -> (lat,lng)
            }

            // 원본 웨이포인트도 seq 부여해서 같이 반환(프론트 비교용)
            List<WayPreviewResponse.LatLngSeq> original = new ArrayList<>();
            for (int i = 0; i < req.waypoints().size(); i++) {
                var w = req.waypoints().get(i);
                original.add(new WayPreviewResponse.LatLngSeq(
                        w.seq() != null ? w.seq() : i, w.lat(), w.lng()
                ));
            }

            // GeoJSON 그대로 전달(미리보기 라인 렌더용)
            Map<String, Object> routeGeoJson = mapper.convertValue(geometry, Map.class);

            return new WayPreviewResponse(pathPoints, routeGeoJson, original);

        } catch (Exception e) {
            throw new RuntimeException("Preview build failed", e);
        }
    }

    /**
     * 폴리라인([lon,lat])을 m단위로 등간격 재샘플링합니다.
     * - 원래 꼭지점은 가능한 포함되고
     * - 마지막 점 포함
     */
    private List<double[]> resamplePolylineByMeters(List<double[]> lonLat, double stepMeters) {
        if (lonLat.size() < 2) return lonLat;

        // 결과 리스트
        List<double[]> out = new ArrayList<>();
        out.add(lonLat.get(0));

        double remaining = stepMeters;
        double[] prev = lonLat.get(0);
        double accDistFromPrev = 0;

        for (int i = 1; i < lonLat.size(); i++) {
            double[] curr = lonLat.get(i);
            double segLen = haversineMeters(prev[1], prev[0], curr[1], curr[0]); // (lat,lon) 순서로 넣어야 함

            if (accDistFromPrev + segLen < remaining) {
                accDistFromPrev += segLen;
                prev = curr;
                continue;
            }

            // seg 내에서 필요한 만큼 샘플링
            double distToCover = remaining - accDistFromPrev;
            double ratio = distToCover / segLen;

            double lonA = prev[0], latA = prev[1];
            double lonB = curr[0], latB = curr[1];

            // 선형 보간(경위도 직선 보간이지만 step이 작으면 충분히 근사)
            double lonI = lonA + (lonB - lonA) * ratio;
            double latI = latA + (latB - latA) * ratio;

            out.add(new double[]{lonI, latI});

            // 이제 샘플 지점을 새로운 prev처럼 두고, 남은 거리 다시 계산
            prev = new double[]{lonI, latI};
            accDistFromPrev = 0;
            remaining = stepMeters;
            i--; // 같은 세그먼트에서 계속 소비
        }

        // 마지막 꼭지점 보장
        double[] last = lonLat.get(lonLat.size() - 1);
        if (!equalsLonLat(out.get(out.size() - 1), last)) {
            out.add(last);
        }
        return out;
    }

    private boolean equalsLonLat(double[] a, double[] b) {
        return Math.abs(a[0] - b[0]) < 1e-9 && Math.abs(a[1] - b[1]) < 1e-9;
    }

    /** 하버사인 거리(m) */
    private double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371000.0; // 지구 반지름(m)
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*
                        Math.sin(dLon/2)*Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }
}