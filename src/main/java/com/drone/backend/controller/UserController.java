package com.drone.backend.controller;

// UserController.java

import com.drone.backend.config.JwtUtil;
import com.drone.backend.domain.User;
import com.drone.backend.dto.UserRequest;
import com.drone.backend.dto.UserResponse;
import com.drone.backend.repository.UserRepository;
import com.drone.backend.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    //회원가입 api /user/join
    @PostMapping("/join")
    public ResponseEntity<Map<String, String>> register(@RequestBody UserRequest.Join dto) {
        userService.register(dto);
        Map<String, String> response = new HashMap<>();
        response.put("message", "회원가입 성공");
        return ResponseEntity.ok(response);
    }

    //로그인 api /user/login
    @PostMapping("/login")
    public ResponseEntity<UserResponse.Login> login(@RequestBody UserRequest.Login dto, HttpServletResponse response) {
        UserResponse.Login login = userService.login(dto);

        ResponseCookie cookie = ResponseCookie.from("jwtToken", login.getToken())
                .httpOnly(true)
                .secure(false) // HTTPS일 경우 true
                .path("/")
                .maxAge(60 * 60) // 1시간
                .build();
        // 응답에 Set-Cookie 헤더 추가
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        // (선택) body에 메시지를 줄 수도 있고 안 줄 수도 있음
        return ResponseEntity.ok(login);
    }
    //정보 불러오는 api /user/me
    @GetMapping("/me")
    public ResponseEntity<UserResponse.Info> getMyInfo(HttpServletRequest request) {
        String token = jwtUtil.extractTokenFromRequest(request);
        Long id = jwtUtil.getId(token);

        UserResponse.Info user = userService.getUserInfo(id);  // ID로 사용자 정보 조회
        return ResponseEntity.ok(user);
    }
    //계정 정보 수정 api /user/me
    //아이디 중복 확인 api /user/check-userId
    @GetMapping("/check-userId")
    public ResponseEntity<Map<String, Boolean>> checkUserIdDuplicate(@RequestParam String userId) {
        boolean exists = userService.checkUserIdExists(userId);
        Map<String, Boolean> result = new HashMap<>();
        result.put("exists", exists);
        return ResponseEntity.ok(result);
    }
    @PutMapping ("/me")
    public ResponseEntity<String> updateMyInfo(@RequestBody UserRequest.Update dto, HttpServletRequest request) {
        String token = jwtUtil.extractTokenFromRequest(request);
        Long id = jwtUtil.getId(token);
        User user = userRepository.findById(id).orElse(null);
        userService.updateUserInfo(user, dto);
        return ResponseEntity.ok("사용자 정보가 성공적으로 수정되었습니다.");
    }
    //계정 삭제 api /user/me
    @DeleteMapping("/me")
    public ResponseEntity<String> deleteMyAccount(HttpServletRequest request, HttpServletResponse response) {
        String token = jwtUtil.extractTokenFromRequest(request);
        Long userId = jwtUtil.getId(token);
        userService.deleteUser(userId);

        Cookie jwtCookie = new Cookie("jwtToken", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0); // 쿠키 즉시 만료
        jwtCookie.setSecure(true); // HTTPS 환경에서만 전송

        response.addCookie(jwtCookie); // 쿠키 삭제 적용
        return ResponseEntity.ok("계정이 성공적으로 삭제되었습니다.");
    }

    // UserController.java
    @PostMapping("/verify-password")
    public ResponseEntity<Map<String, String>> verifyPassword(@RequestBody UserRequest.PasswordRequest request, HttpServletRequest httpRequest) {
        String token = jwtUtil.extractTokenFromRequest(httpRequest);
        Long id = jwtUtil.getId(token);

        boolean isValid = userService.verifyPassword(id, request.getPwd());
        if (isValid) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "비밀번호 확인 완료");
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "비밀번호가 일치하지 않습니다"));
        }
    }


    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletResponse response) {
        // JWT 쿠키 삭제 (expires 설정)
        Cookie jwtCookie = new Cookie("jwtToken", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0); // 쿠키 즉시 만료
        jwtCookie.setSecure(true); // HTTPS 환경에서만 전송

        response.addCookie(jwtCookie); // 쿠키 삭제 적용

        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("message", "로그아웃 성공");
        return ResponseEntity.ok(responseBody);
    }
}