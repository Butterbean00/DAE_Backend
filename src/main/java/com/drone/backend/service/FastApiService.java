package com.drone.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FastApiService {

    private final WebClient fastApiWebClient; // baseUrl 설정 필요

    public void registerMission(Long droneId, Long videoId) {
        fastApiWebClient.post()
                .uri("/mission/register")
                .bodyValue(Map.of("droneId", droneId, "videoId", videoId))
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}