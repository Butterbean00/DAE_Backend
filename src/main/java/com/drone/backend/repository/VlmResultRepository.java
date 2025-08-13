package com.drone.backend.repository;

import com.drone.backend.domain.VlmResult;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VlmResultRepository extends JpaRepository<VlmResult, Long> {
    void deleteByVideo_videoId(Long videoVideoId);
}
