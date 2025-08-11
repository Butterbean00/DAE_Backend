package com.drone.backend.dto;

import lombok.Getter;
import lombok.Setter;

public class PatrolRequest {
    @Getter
    @Setter
    public static class Create {
        private Long wayId;
        private Long droneId;
        private String patrolName;
    }

    @Getter
    @Setter
    public static class Update {
        private Long wayId;
        private Long droneId;
        private String patrolName;
    }
}
