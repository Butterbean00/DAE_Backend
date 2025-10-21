package com.drone.backend.service;

import com.drone.backend.domain.Video;
import com.drone.backend.domain.VlmResult;
import com.drone.backend.dto.VlmResultRequest;
import com.drone.backend.repository.VideoRepository;
import com.drone.backend.repository.VlmResultRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VlmResultService {
    private final VlmResultRepository vlmResultRepository;
    private final VideoRepository videoRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public void saveAnomalyResult(VlmResultRequest.Save requestDto) {
        Video video = videoRepository.findById(requestDto.getVideoId())
                .orElseThrow(() -> new EntityNotFoundException("Invalid video ID"));

        VlmResult anomaly = VlmResult.builder()
                .video(video)
                .behavior(requestDto.getBehavior())
                .startTimeIn(requestDto.getStartTimeIn())
                .endTimeIn(requestDto.getEndTimeIn())
                .description(requestDto.getDescription())
                .build();

        vlmResultRepository.save(anomaly);

        // ✅ 커밋 완료 후 WebSocket 전송 예약
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                Map<String, Object> payload = Map.of(
                        "type", "ANOMALY",
                        "videoId", video.getVideoId(),
                        "behavior", anomaly.getBehavior(),
                        "startTimeIn", anomaly.getStartTimeIn(),
                        "endTimeIn", anomaly.getEndTimeIn(),
                        "description", anomaly.getDescription()
                );

                messagingTemplate.convertAndSend("/topic/videos/" + video.getVideoId() + "/anomalies", (Object)payload);
            }
        });
    }
}
