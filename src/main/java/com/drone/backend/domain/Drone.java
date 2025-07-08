package com.drone.backend.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "drones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Drone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long droneId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id", nullable = false)
    private User user;

    @Column(name = "drone_Name", nullable = false, length = 15)
    private String droneName;

    @Column(name = "drone_Number", nullable = false, length = 50)
    private String droneNumber;

    @Column(name = "drone_Image", length = 200)
    private String droneImage;

    @Column(name = "drone_Checkdate")
    private LocalDateTime droneCheckdate;
}
