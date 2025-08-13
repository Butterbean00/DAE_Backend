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

    @Column(name = "anomaly_Type", nullable = false, length = 15)
    private String behavior;

    @Column(name = "start_Time_In", nullable = false)
    private LocalDateTime startTimeIn;

    @Column(name = "end_Time_In", nullable = false)
    private LocalDateTime endTimeIn;

    @Column(name = "descript", nullable = false, length = 200)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_Id")
    private Video video;
}
