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

@Service
@RequiredArgsConstructor
public class VlmResultService {
    private final VlmResultRepository vlmResultRepository;
    private final VideoRepository videoRepository;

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
    }
}
