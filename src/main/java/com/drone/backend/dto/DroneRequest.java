package com.drone.backend.dto;

import lombok.*;

public class DroneRequest {
    @Getter
    @Setter
    @Data
    public static class Register{
        private String userId;
        private String droneName;
        private String droneNumber;
        private String droneImage;
        private String droneCheckdate;
    }

}
