package com.drone.backend.dto;

import lombok.*;

public class WayRequest {
    @Getter
    @Setter
    @Data
    public static class WayRegister{
        private String wayName;
        private String wayComment;
    }
}
