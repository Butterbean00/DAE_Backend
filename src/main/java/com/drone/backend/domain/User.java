package com.drone.backend.domain;

import jakarta.persistence.*;
import lombok.*;

// DB테이블 설계에 맞게 수정 필요

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_Id", nullable = false, length = 16)
    private String userId;

    @Column(name = "pwd", nullable = false, length = 512)
    private String pwd;

    @Column(name = "email", nullable = false, length = 25)
    private String email;

    @Column(name = "name", nullable = false, length = 20)
    private String name;
}
