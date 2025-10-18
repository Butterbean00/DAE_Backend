package com.drone.backend.dto;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

public class VideoRequest {

    @Setter
    @Getter
    @Data
    public static class Create {
        private String videoName;
        private LocalDateTime startTime;
        private Long patrolId;
    }

    @Getter
    @Setter
    @Data
    public static class Update {
        private String videoUrl;
        private LocalDateTime endTime;
    }

    @Getter
    @Setter
    @Data
    public static class Ready {
        private Long videoId;
        private String path;
        private String droneId;
    }

}
