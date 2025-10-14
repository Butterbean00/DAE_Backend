package com.drone.backend.dto;

import lombok.*;

import java.time.LocalDateTime;

public class DroneResponse {
    @Getter
    @Setter
    @AllArgsConstructor
    public static class Search{
        private Long droneId;        // 🔧 추가: 드론 ID
        private String droneName;
        private String droneImage;
        private String droneNumber;  // 🔧 추가: 드론 번호 (프론트엔드에서 필요)
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class DetailSearch{
        private String droneName;
        private String droneImage;
        private String droneNumber;
        private LocalDateTime droneCheckdate;
    }


}
