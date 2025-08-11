package com.drone.backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "patrols")
@Getter
@Setter
@NoArgsConstructor
public class Patrol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long patrolId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "way_Id", nullable = false)
    private Way way;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Drone_Id", nullable = false)
    private Drone drone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id", nullable = false)
    private User user;


    @Column(name = "patrol_Name", length = 25)
    private String patrolName;

}