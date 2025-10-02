package com.drone.backend.dto;

import lombok.*;

import java.time.LocalDateTime;

public class DroneResponse {
    @Getter
    @Setter
    @AllArgsConstructor
    public static class Search{
        private String droneName;
        private String droneImage;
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
