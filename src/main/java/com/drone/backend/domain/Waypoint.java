package com.drone.backend.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "waypoints")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Waypoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long wpId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "way_id", nullable = false)
    private Way way;

    @Column(name = "step", nullable = false)
    private Long step;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "address", length = 100)
    private String address;

    @Column(name = "ground_Altitude", nullable = false)
    private Double groundAltitude;

    @Column(name = "flight_Altitude", nullable = false)
    private Double flightAltitude;

    @Column(name = "target_Altitude", nullable = false)
    private Double targetAltitude;

}