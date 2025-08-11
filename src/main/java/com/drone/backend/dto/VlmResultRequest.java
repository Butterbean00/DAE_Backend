package com.drone.backend.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

public class VlmResultRequest {

    @Setter
    @Getter
    @Data
    public static class Save {
        private String Behavior;
        private LocalDateTime startTimeIn;
        private LocalDateTime endTimeIn;
        private String description;
        private Long videoId;
    }
}
