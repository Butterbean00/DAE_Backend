package com.drone.backend.service;

import com.drone.backend.domain.Way;
import com.drone.backend.domain.User;
import com.drone.backend.repository.UserRepository;
import com.drone.backend.repository.WayRepository;
import com.drone.backend.dto.WayRequest;
import com.drone.backend.dto.WayResponse;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor

public class WayService {

    private final WayRepository wayRepository;
    private final UserRepository userRepository;

    // 경로 (이름, 설명) 등록
    public void registerWay(WayRequest.WayRegister request, Long userId){
        // 경로 이름 중복 검사
        if (wayRepository.existsByWayNameAndUserId(request.getWayName(), userId)) {
            throw new IllegalArgumentException("해당 사용자에게 이미 존재하는 경로 이름입니다.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        Way way = Way.builder()
                .user(user)
                .wayName(request.getWayName())
                .wayComment(request.getWayComment())
                .build();
        wayRepository.save(way);
    }

    // 경로 이름 중복 확인
    public boolean isWayNameDuplicateForUser(String wayName, Long userId) {
        return wayRepository.existsByWayNameAndUserId(wayName, userId);
    }

    // 경로 조회
    public List<WayResponse.WaySearch> getWaysByUserId(Long userId) {
        List<Way> wayList = wayRepository.findByUser_Id(userId);

        return wayList.stream().map(way ->
                new WayResponse.WaySearch(
                        way.getWayName(),
                        way.getWayComment()
                )).toList();
    }

    // 특정 경로 조회
    public Way getWayDetailByIdAndUserId(Long wayId, Long userId){
        Way way = wayRepository.findByWayId(wayId)
                .orElseThrow(() -> new RuntimeException("경로을 찾을 수 없습니다."));

        if (!way.getUser().getId().equals(userId)) {
            throw new RuntimeException("해당 경로에 접근할 권한이 없습니다.");
        }

        return way;
    }

    // 경로 삭제
    public boolean deleteWay(Long wayId, Long userId) {
        Optional<Way> wayOpt = wayRepository.findById(wayId);
        if (wayOpt.isEmpty()) return false;

        Way way = wayOpt.get();
        if (!way.getUser().getId().equals(userId)) {
            return false; // 사용자 불일치
        }

        wayRepository.delete(way); // 자동으로 waypoints도 삭제됨 (ON DELETE CASCADE)
        return true;
    }


    // 경로 미리보기 아이디 확인
    public boolean isWayOwnedByUser(Long wayId, Long userId) {
        return wayRepository.findByWayId(wayId)
                .map(way -> way.getUser().getId().equals(userId))
                .orElse(false);
    }
}