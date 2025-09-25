package com.drone.backend.dto;

import lombok.*;

public class WayResponse {

    @Getter
    @Setter
    @AllArgsConstructor
    public static class WaySearch {
        private Long wayId;      // ★ 추가
        private String wayName;
        private String wayComment;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class WayDetailSearch {
        private String wayName;
        private String wayComment;
        // 필요하면 여기도 wayId 포함 가능:
        // private Long wayId;
    }
}
