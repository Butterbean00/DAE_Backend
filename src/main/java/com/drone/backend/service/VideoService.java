package com.drone.backend.service;

import com.drone.backend.domain.Patrol;
import com.drone.backend.domain.Video;
import com.drone.backend.dto.VideoRequest;
import com.drone.backend.repository.PatrolRepository;
import com.drone.backend.repository.VideoRepository;
import com.drone.backend.repository.VlmResultRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoService {
    private final VideoRepository videoRepository;
    private final PatrolRepository patrolRepository;
    private final VlmResultRepository vlmResultRepository;
    //비디오 생성 -> 순찰 시작 시 같이 실행
    @Transactional
    public Long createVideo(Long userId, VideoRequest.Create dto) {
        // 1) 순찰 조회
        Patrol patrol = patrolRepository.findById(dto.getPatrolId())
                .orElseThrow(() -> new EntityNotFoundException("Patrol not found"));

        // 2) 소유자 검증 (내 순찰인지)
        if (!patrol.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("권한 없음: 해당 순찰의 소유자가 아닙니다.");
        }

        // 3) 비디오 생성 (기본값 보정)
        LocalDateTime now = LocalDateTime.now();

        String defaultName = "patrol_" + patrol.getPatrolId() + "_" +
                now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        Video video = new Video();
        video.setPatrol(patrol);
        video.setVideoName(dto.getVideoName() != null ? dto.getVideoName() : defaultName);
        video.setStartTime(dto.getStartTime() != null ? dto.getStartTime() : now);

        // 4) 저장 및 ID 반환
        return videoRepository.save(video).getVideoId();
    }
    // 비디오 업데이트 -> 순찰 종료 후 영상 받고 나서 실행
    public void updateVideo(Long videoId, VideoRequest.Update dto) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new EntityNotFoundException("Video not found"));

        video.setVideoUrl(dto.getVideoUrl());
        video.setEndTime(dto.getEndTime());

        videoRepository.save(video);
    }

    @Transactional
    public Long findDroneIdByPatrol(Long patrolId) {
        var patrol = patrolRepository.findById(patrolId)
                .orElseThrow(() -> new EntityNotFoundException("Invalid patrol ID"));
        var drone = patrol.getDrone();
        if (drone == null) {
            throw new EntityNotFoundException("Patrol has no drone assigned");
        }
        return drone.getDroneId(); // Drone 엔티티에 droneId 필드 있다고 가정
    }

    @Transactional
    public void deleteVideo(Long videoId, Long userId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new EntityNotFoundException("Video not found"));

        // 소유자 검증 (Video -> Patrol -> User)
        Long ownerId = video.getPatrol().getUser().getId();
        if (!ownerId.equals(userId)) {
            throw new SecurityException("삭제 권한이 없습니다.");
        }

        // 연관 결과 정리 (FK 제약에 따라 필요)
        vlmResultRepository.deleteByVideo_videoId(videoId); // or CascadeType.REMOVE 설정

        videoRepository.delete(video);
    }
}
