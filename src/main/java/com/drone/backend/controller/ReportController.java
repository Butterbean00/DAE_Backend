package com.drone.backend.controller;

import com.drone.backend.dto.ReportRequest;
import com.drone.backend.service.MailService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/report")
public class ReportController {

    private final MailService mailService;

    public ReportController(MailService mailService) {
        this.mailService = mailService;
    }

    /** ① JSON 방식 (영상은 URL로 전달) */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public String reportJson(@Valid @RequestBody ReportRequest req) throws Exception {
        mailService.sendReportEmail(
                req.getOccurredAt(),
                req.getLatitude(),
                req.getLongitude(),
                req.getDescription(),
                req.getVideoUrl(),
                null
        );
        return "신고 접수: 메일 발송 완료";
    }

    /** ② Multipart 방식 (영상 파일 첨부) */
    @PostMapping(
            path = "/with-file",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.TEXT_PLAIN_VALUE   // 선택: 응답을 단순 텍스트로
    )
    public String reportWithFile(
            @RequestParam("occurredAt") String occurredAt,
            @RequestParam("latitude") Double latitude,
            @RequestParam("longitude") Double longitude,
            @RequestParam("description") String description,
            @RequestPart(value = "video", required = false) MultipartFile video
    ) throws Exception {
        mailService.sendReportEmail(
                occurredAt, latitude, longitude, description, null, video
        );
        return "신고 접수 완료.";
    }
}