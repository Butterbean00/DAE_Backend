package com.drone.backend.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${report.mail.to}")
    private String to;

    @Value("${report.mail.from}")
    private String from;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendReportEmail(
            String occurredAt,
            Double lat, Double lon,
            String description,
            @Nullable String videoUrl,
            @Nullable MultipartFile videoFile
    ) throws Exception {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject("[신고 접수] 이상행동 보고");

        String locationLine = String.format("(%.6f, %.6f)", lat, lon);

        String textBody = String.format(
                "신고 완료하였습니다.%n%n이상행동 발생 시간 : %s%n이상행동 발생 위치 : %s%n이상행동 상황 설명 : %s%n영상 : %s%n",
                occurredAt,
                locationLine,
                description,
                (videoUrl != null && !videoUrl.isBlank()) ? videoUrl : (videoFile != null ? "(첨부파일)" : "(없음)")
        );

        String htmlBody = """
                <div style="font-family:Arial,Helvetica,sans-serif;line-height:1.6">
                  <h2>신고 완료하였습니다.</h2>
                  <p><b>이상행동 발생 시간 :</b> %s</p>
                  <p><b>이상행동 발생 위치 :</b> %s</p>
                  <p><b>이상행동 상황 설명 :</b><br/>%s</p>
                  <p><b>영상 :</b> %s</p>
                </div>
                """.formatted(
                escape(occurredAt),
                escape(locationLine),
                nl2br(escape(description)),
                (videoUrl != null && !videoUrl.isBlank())
                        ? "<a href=\"" + escape(videoUrl) + "\">영상 링크</a>"
                        : (videoFile != null ? "첨부파일" : "없음")
        );

        helper.setText(textBody, htmlBody);

        if (videoFile != null && !videoFile.isEmpty()) {
            helper.addAttachment(safeFilename(videoFile.getOriginalFilename()), videoFile);
        }

        mailSender.send(message);
    }

    // --- 유틸 ---
    private static String escape(String s) {
        return s == null ? "" : s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
    private static String nl2br(String s) { return s.replace("\n", "<br/>"); }
    private static String safeFilename(String name) {
        if (name == null || name.isBlank()) return "video.mp4";
        return name.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t\\u0000]+", "_");
    }
}