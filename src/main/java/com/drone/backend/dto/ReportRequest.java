package com.drone.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// 신고 JSON 전송용 DTO (영상 파일은 /with-file 엔드포인트에서 Multipart로 받음)

public class ReportRequest {
    /** ISO-8601 예: 2025-10-10T13:20:00+09:00 */
    @NotBlank
    private String occurredAt;

    @NotNull
    private Double latitude;

    @NotNull
    private Double longitude;

    // 상황 설명
    @NotBlank
    private String description;

    /** 선택: 영상 URL (사전 업로드 후 링크만 보낼 때) */
    private String videoUrl;

    // --- getters/setters ---
    public String getOccurredAt() { return occurredAt; }
    public void setOccurredAt(String occurredAt) { this.occurredAt = occurredAt; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
}