package com.drone.backend.dto;

import lombok.*;

public class WayResponse {
    @Getter
    @Setter
    @AllArgsConstructor
    public static class WaySearch{
        private String wayName;
        private String wayComment;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class WayDetailSearch{
        private String wayName;
        private String wayComment;
    }
}
