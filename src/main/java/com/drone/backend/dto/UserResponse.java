package com.drone.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

public class UserResponse {

    @Getter
    @AllArgsConstructor
    @Data
    public static class Login {
        private String token;
    }

    @Getter @AllArgsConstructor
    public static class Info {
        private Long id;
        private String username;
        private String email;
    }
}