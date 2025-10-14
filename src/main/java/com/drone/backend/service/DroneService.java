package com.drone.backend.service;


import com.drone.backend.domain.Drone;
import com.drone.backend.domain.User;
import com.drone.backend.dto.DroneRequest;
import com.drone.backend.repository.DroneRepository;
import com.drone.backend.dto.DroneResponse;
import com.drone.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor

public class DroneService {

    private final DroneRepository droneRepository;
    private final UserRepository userRepository;

    // 드론 등록
    public void registerDrone(DroneRequest.Register request, Long userId) {
        // 드론 이름 중복 검사
        if (droneRepository.existsByDroneNameAndUserId(request.getDroneName(), userId)) {
            throw new IllegalArgumentException("해당 사용자에게 이미 존재하는 드론 이름입니다.");
        }

        // 드론 번호 중복 검사
        if (droneRepository.existsByDroneNumber(request.getDroneNumber())) {
            throw new IllegalArgumentException("이미 존재하는 드론 번호입니다.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        MultipartFile image = request.getDroneImage();
        // 이미지 저장 로직 예시 (파일 이름만 저장)
        String filename = image.getOriginalFilename();

        Drone drone = Drone.builder()
                .user(user)
                .droneName(request.getDroneName())
                .droneNumber(request.getDroneNumber())
                .droneImage(filename)
                .droneCheckdate(
                        request.getDroneCheckdate() != null
                                ? request.getDroneCheckdate()
                                : null
                )
                .build();

        droneRepository.save(drone);
    }

    // 드론 이름 중복 검사
    public boolean isDroneNameDuplicateForUser(String droneName, Long userId) {
        return droneRepository.existsByDroneNameAndUserId(droneName, userId);
    }
    // 드론 번호 중복 검사
    public boolean isDroneNumberDuplicate(String droneNumber) {
        return droneRepository.existsByDroneNumber(droneNumber);
    }

    // 드론 조회
    public List<DroneResponse.Search> getDronesByUserId(Long userId) {
        List<Drone> droneList = droneRepository.findByUser_Id(userId);

        return droneList.stream().map(drone ->
                new DroneResponse.Search(
                        drone.getDroneId(),      // 🔧 추가: 드론 ID
                        drone.getDroneName(),
                        drone.getDroneImage(),
                        drone.getDroneNumber()   // 🔧 추가: 드론 번호
                )).toList();
    }

    // 특정 드론 조회
    // 서비스에서 userid 드론 소유 권한
    public Drone getDroneDetailByIdAndUserId(Long droneId, Long userId) {
        Drone drone = droneRepository.findByDroneId(droneId)
                .orElseThrow(() -> new RuntimeException("드론을 찾을 수 없습니다."));

        if (!drone.getUser().getId().equals(userId)) {
            throw new RuntimeException("해당 드론에 접근할 권한이 없습니다.");
        }

        return drone;
    }

    // 특정 드론 정보 수정
    @Transactional
    public Drone updateDroneInfo(Long droneId, Long userId, DroneRequest.Update request) {
        Drone drone = droneRepository.findByDroneId(droneId)
                .orElseThrow(() -> new RuntimeException("드론을 찾을 수 없습니다."));

        if (!drone.getUser().getId().equals(userId)) {
            throw new RuntimeException("해당 드론을 수정할 권한이 없습니다.");
        }

        // 이름이 바뀌었고, 바꾸려는 이름이 이미 존재하면 예외 발생
        if (!drone.getDroneName().equals(request.getDroneName()) &&
                droneRepository.existsByDroneNameAndUserId(request.getDroneName(), userId)) {
            throw new RuntimeException("이미 존재하는 드론 이름입니다.");
        }

        drone.setDroneName(request.getDroneName());
        drone.setDroneCheckdate(request.getDroneCheckdate());

        return drone; // 변경 감지로 JPA가 자동 업데이트
    }

    // 드론 삭제 서비스
    @Transactional
    public void deleteDrone(Long droneId, Long userId) {
        System.out.println("[DELETE] 삭제 요청 - 드론ID: " + droneId + ", 사용자ID: " + userId);

        Drone drone = droneRepository.findByDroneId(droneId)
                .orElseThrow(() -> {
                    System.out.println("[DELETE] 드론을 찾을 수 없음: " + droneId);
                    return new RuntimeException("드론을 찾을 수 없습니다.");
                });

        System.out.println("[DELETE] 드론 소유자 ID: " + drone.getUser().getId());

        if (!drone.getUser().getId().equals(userId)) {
            System.out.println("[DELETE] 권한 없음 - 요청자: " + userId + ", 소유자: " + drone.getUser().getId());
            throw new RuntimeException("해당 드론을 삭제할 권한이 없습니다.");
        }

        droneRepository.delete(drone);
        System.out.println("[DELETE] 드론 삭제 완료");
    }

}

