package com.drone.backend.controller;

import com.drone.backend.dto.PatrolRequest;
import com.drone.backend.dto.PatrolResponse;
import com.drone.backend.service.PatrolService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patrols")
@RequiredArgsConstructor
public class PatrolController {

    private final PatrolService patrolService;

    //순찰 생성
    @PostMapping("/create")
    public ResponseEntity<?> createPatrol(HttpServletRequest request,
                                          @RequestBody PatrolRequest.Create patrolRequest) {
        patrolService.createPatrol(request, patrolRequest);
        return ResponseEntity.ok("순찰 생성 완료");
    }

    //순찰 정보 수정
    @PutMapping("/{patrolId}")
    public ResponseEntity<?> updatePatrol(@PathVariable Long patrolId,
                                          HttpServletRequest request,
                                          @RequestBody PatrolRequest.Update patrolRequest) {
        try {
            patrolService.updatePatrol(patrolId, request, patrolRequest);
            return ResponseEntity.ok("순찰 정보 수정 완료");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    //내 순찰 정보 조회
    @GetMapping("/my")
    public ResponseEntity<?> getMyPatrols(HttpServletRequest request) {
        List<PatrolResponse.Detail> patrolResponses = patrolService.getMyPatrols(request);
        return ResponseEntity.ok(patrolResponses);
    }

    //순찰 삭제
    @DeleteMapping("/{patrolId}")
    public ResponseEntity<?> deletePatrol(@PathVariable Long patrolId,
                                          HttpServletRequest request) {
        try {
            patrolService.deletePatrol(patrolId, request);
            return ResponseEntity.ok("순찰 삭제 완료");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
}
