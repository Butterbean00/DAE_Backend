package com.drone.backend.domain;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VlmResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long resultId;


    private String behavior;

    private LocalDateTime startTimeIn;

    private LocalDateTime endTimeIn;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_Id")
    private Video video;
}
