package com.drone.backend.service;

import com.drone.backend.domain.Waypoint;
import com.drone.backend.dto.Mission.*;
import com.drone.backend.repository.WaypointRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class MissionService {
    private final WaypointRepository waypointRepository;

    @Qualifier("jetsonClient")
    private final WebClient jetsonClient;

    // 재시도 설정
    private static final Duration INITIAL_DELAY = Duration.ofSeconds(2); // 첫 전송 전 2초 대기
    private static final Duration BASE_BACKOFF = Duration.ofSeconds(2);  // 기본 백오프
    private static final Duration MAX_BACKOFF  = Duration.ofSeconds(20); // 최대 백오프
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10); // 단일 요청 타임아웃

    public MissionRes startMission(Long wayId, boolean autoTakeoff) {
        List<Waypoint> entities = waypointRepository.findByWay_WayIdOrderByStepAsc(wayId);
        if (entities.isEmpty()) {
            throw new IllegalArgumentException("No waypoints for wayId=" + wayId);
        }

        List<WaypointDto> wps = entities.stream()
                .map(e -> new WaypointDto(
                        e.getStep().intValue(),
                        e.getLatitude(),
                        e.getLongitude(),
                        107.0
                ))
                .toList();

        MissionReq req = new MissionReq(wps, autoTakeoff);

        // 첫 시도 전 2초 대기
        sleepSilently(INITIAL_DELAY);

        int attempt = 0;
        while (true) {
            attempt++;
            try {
                log.info("[Mission] Sending to Jetson (attempt #{})", attempt);

                MissionRes res = jetsonClient.post()
                        .uri("/mission/start")
                        .bodyValue(req)
                        .retrieve()
                        .onStatus(HttpStatusCode::is4xxClientError, clientResp -> {
                            // 4xx면 재시도해도 의미 없으니 즉시 실패
                            return clientResp.createException()
                                    .map(ex -> new IllegalStateException("Client error " +
                                            clientResp.statusCode().value() + ": " + ex.getMessage(), ex));
                        })
                        .bodyToMono(MissionRes.class)
                        .block(REQUEST_TIMEOUT); // 각 요청별 타임아웃

                log.info("[Mission] Success on attempt #{}: {}", attempt, res);
                return res;

            } catch (WebClientResponseException e) {
                int code = e.getStatusCode().value();
                // 5xx면 백오프 후 재시도
                if (code >= 500 && code < 600) {
                    log.warn("[Mission] Server error {} on attempt #{} -> will retry", code, attempt);
                    sleepSilently(nextBackoff(attempt));
                    continue;
                }
                // 그 외 상태코드는 즉시 실패
                log.error("[Mission] Non-retriable HTTP error {} on attempt #{}: {}", code, attempt, e.getMessage());
                throw e;

            } catch (WebClientRequestException e) {
                // 네트워크/연결 오류는 재시도
                log.warn("[Mission] Network error on attempt #{} -> will retry: {}", attempt, e.getMessage());
                sleepSilently(nextBackoff(attempt));
            } catch (Exception e) {
                // 기타 예외는 재시도(필요시 좁혀도 됨)
                log.warn("[Mission] Unexpected error on attempt #{} -> will retry: {}", attempt, e.getMessage());
                sleepSilently(nextBackoff(attempt));
            }
        }
    }

    /** 지수 백오프 + 약간의 지터 */
    private Duration nextBackoff(int attempt) {
        long backoffSec = (long) Math.min(
                MAX_BACKOFF.getSeconds(),
                BASE_BACKOFF.getSeconds() * Math.pow(2, Math.max(0, attempt - 1))
        );
        // 0~500ms 랜덤 지터 추가
        long jitterMillis = ThreadLocalRandom.current().nextLong(0, 500);
        return Duration.ofSeconds(backoffSec).plusMillis(jitterMillis);
    }

    private void sleepSilently(Duration d) {
        try {
            Thread.sleep(d.toMillis());
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}