package com.drone.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 0. /telemetry 요청은 JWT 검사 안 함 (패스) -> 로그인에 관계 없이 그냥 값을 받아야 하니까
        String path = request.getRequestURI();
        String method = request.getMethod();
        System.out.println("[JwtFilter] URI = " + path);  // 🔍 로그 찍어보면 바로 확인 가능

        // prefix가 있어도 허용되도록 contains 사용
        if (path.contains("/telemetry")
                || path.contains("/user/login")
                || path.contains("/user/join")
                || path.contains("/user/check-userId")
                || path.contains("/healthcheck")
                || (path.contains("/anomalies") && "POST".equalsIgnoreCase(method))
                || (path.contains("/videos/ready") && "POST".equalsIgnoreCase(method))) {
            filterChain.doFilter(request, response);
            return;
        }



        String token = null;

        //  1. Authorization 헤더에서 먼저 찾기 (새로 추가!)
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7); // "Bearer " 제거
            logger.info("token from Authorization header: " + token);
        }

        //  2. 헤더에 없으면 쿠키에서 찾기 (기존 코드)
        if (token == null) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("jwtToken".equals(cookie.getName())) {
                        token = cookie.getValue();
                        logger.info("token from cookie: " + token);
                        break;
                    }
                }
            }
        }

        // 토큰이 없거나 유효하지 않은 경우
        if (token == null) {
            logger.error("JWT 토큰이 헤더와 쿠키 모두에 없습니다.");
            filterChain.doFilter(request, response);
            return;
        }

        // 토큰 만료 여부 확인
        if (jwtUtil.isExpired(token)) {
            logger.error("Token이 만료되었습니다.");
            filterChain.doFilter(request, response);
            return;
        }

        // username과 memberId 추출
        String name = jwtUtil.getName(token);
        Long Id = jwtUtil.getId(token);

        // 인증 객체 설정
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(name, null, List.of(new SimpleGrantedAuthority("USER")));
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        filterChain.doFilter(request, response);
    }
}