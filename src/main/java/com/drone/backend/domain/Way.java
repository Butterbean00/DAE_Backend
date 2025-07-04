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

    @Column(name = "id", nullable = false)
    private Long id; //사용자 pk

    @Column(name = "way_Name", nullable = false, length = 16)
    private String wayName;

    @Column(name = "way_Comment", length = 100)
    private String wayComment;
}
