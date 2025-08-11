package com.drone.backend.controller;

import com.drone.backend.dto.VlmResultRequest;
import com.drone.backend.service.VlmResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/anomalies")
@RequiredArgsConstructor
public class VlmResultController {

    private final VlmResultService vlmResultService;

    /** VLM 이상행동 결과 저장 (FastAPI/모델이 호출) */
    @PostMapping
    public ResponseEntity<String> saveAnomalyResult(@RequestBody VlmResultRequest.Save requestDto) {
        vlmResultService.saveAnomalyResult(requestDto);
        return ResponseEntity.ok("Anomaly result saved.");
    }
}
