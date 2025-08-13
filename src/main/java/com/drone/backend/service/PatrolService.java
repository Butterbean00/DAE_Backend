package com.drone.backend.service;

import com.drone.backend.config.JwtUtil;
import com.drone.backend.domain.Drone;
import com.drone.backend.domain.Patrol;
import com.drone.backend.domain.User;
import com.drone.backend.domain.Way;
import com.drone.backend.dto.PatrolRequest;
import com.drone.backend.dto.PatrolResponse;
import com.drone.backend.repository.DroneRepository;
import com.drone.backend.repository.PatrolRepository;
import com.drone.backend.repository.UserRepository;
import com.drone.backend.repository.WayRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatrolService {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PatrolRepository patrolRepository;
    private final WayRepository wayRepository;
    private final DroneRepository droneRepository;

    public void createPatrol(HttpServletRequest request, PatrolRequest.Create patrolRequest) {
        Long id = jwtUtil.getId(jwtUtil.extractTokenFromRequest(request));

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("사용자 없음"));
        Way way = wayRepository.findById(patrolRequest.getWayId())
                .orElseThrow(() -> new RuntimeException("경로 없음"));
        Drone drone = droneRepository.findById(patrolRequest.getDroneId())
                .orElseThrow(() -> new RuntimeException("드론 없음"));

        Patrol patrol = new Patrol();
        patrol.setPatrolName(patrolRequest.getPatrolName());
        patrol.setUser(user);
        patrol.setWay(way);
        patrol.setDrone(drone);

        patrolRepository.save(patrol);
    }

    public void updatePatrol(Long patrolId, HttpServletRequest request, PatrolRequest.Update patrolRequest) {
        Long userId = jwtUtil.getId(jwtUtil.extractTokenFromRequest(request));

        Patrol patrol = patrolRepository.findById(patrolId)
                .orElseThrow(() -> new RuntimeException("순찰 정보 없음"));

        if (!patrol.getUser().getId().equals(userId)) {
            throw new RuntimeException("수정 권한 없음");
        }

        Way way = wayRepository.findById(patrolRequest.getWayId())
                .orElseThrow(() -> new RuntimeException("경로 없음"));
        Drone drone = droneRepository.findById(patrolRequest.getDroneId())
                .orElseThrow(() -> new RuntimeException("드론 없음"));

        patrol.setPatrolName(patrolRequest.getPatrolName());
        patrol.setWay(way);
        patrol.setDrone(drone);
        patrolRepository.save(patrol);
    }

    public List<PatrolResponse.Detail> getMyPatrols(HttpServletRequest request) {
        Long id = jwtUtil.getId(jwtUtil.extractTokenFromRequest(request));
        List<Patrol> patrols = patrolRepository.findAllByUser_Id(id);

        return patrols.stream().map(patrol -> {
            PatrolResponse.Detail detail = new PatrolResponse.Detail();
            detail.setPatrolId(patrol.getPatrolId());
            detail.setPatrolName(patrol.getPatrolName());
            detail.setDroneName(patrol.getDrone() != null ? patrol.getDrone().getDroneName() : "등록된 드론 없음");
            detail.setWayName(patrol.getWay() != null ? patrol.getWay().getWayName() : "등록된 경로 없음");
            return detail;
        }).collect(Collectors.toList());
    }

    public void deletePatrol(Long patrolId, HttpServletRequest request) {
        Long userId = jwtUtil.getId(jwtUtil.extractTokenFromRequest(request));

        Patrol patrol = patrolRepository.findById(patrolId)
                .orElseThrow(() -> new RuntimeException("순찰 정보 없음"));

        if (!patrol.getUser().getId().equals(userId)) {
            throw new RuntimeException("삭제 권한 없음");
        }

        patrolRepository.delete(patrol);
    }
}
