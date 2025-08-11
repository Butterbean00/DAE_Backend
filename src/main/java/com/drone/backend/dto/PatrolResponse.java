package com.drone.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

public class PatrolResponse {
    @Getter
    @Setter
    public static class Detail {
        private Long patrolId;
        private String droneName;
        private String wayName;
        private String patrolName;
    }
}
