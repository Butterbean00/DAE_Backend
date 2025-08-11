package com.drone.backend.domain;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name="videos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long videoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patrol_Id", nullable = false)
    private Patrol patrol;

    @Column(name = "video_Name", nullable = false, length = 30)
    private String videoName;

    @Column(name = "video_Url", length = 200)
    private String videoUrl;

    @Column(name = "start_Time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_Time")
    private LocalDateTime endTime;
}
