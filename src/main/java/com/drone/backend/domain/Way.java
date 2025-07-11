package com.drone.backend.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ways")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Way {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long wayId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id", nullable = false)
    private User user;

    @Column(name = "way_Name", nullable = false, length = 16)
    private String wayName;

    @Column(name = "way_Comment", length = 100)
    private String wayComment;

    @OneToMany(mappedBy = "way", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<Waypoint> waypoints = new java.util.ArrayList<>();
}
