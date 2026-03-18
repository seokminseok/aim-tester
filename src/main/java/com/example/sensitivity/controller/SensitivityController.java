package com.example.sensitivity.controller;

import com.example.sensitivity.domain.SensitivitySession;
import com.example.sensitivity.dto.SensitivityLogRequest;
import com.example.sensitivity.dto.SensitivityRecommendationResponse;
import com.example.sensitivity.service.SensitivityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*") // 이 줄을 추가해야 브라우저에서 차단 안 당해요!
@RestController // REST API 컨트롤러임을 의미하며, 기본 응답 포맷은 JSON입니다.
@RequestMapping("/api/v1/sensitivity") // 공통 URL prefix
public class SensitivityController {

    private final SensitivityService sensitivityService;

    public SensitivityController(SensitivityService sensitivityService) {
        this.sensitivityService = sensitivityService;
    }

    /**
     * 감도 로그 저장 API
     *
     * - URL: POST /api/v1/sensitivity/log
     * - Body: 목표 좌표/클릭 좌표/응답시간을 전달받습니다.
     *
     * 서버 동작:
     * - 목표 좌표와 클릭 좌표의 거리(errorDistance)를 계산
     * - 계산된 오차와 응답시간을 DB에 저장
     */
    @PostMapping("/log")
    public ResponseEntity<SensitivitySession> log(@RequestBody SensitivityLogRequest request) {
        SensitivitySession saved = sensitivityService.logSensitivity(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * 감도 추천 API (예시)
     *
     * - URL: GET /api/v1/sensitivity/recommend?limit=10
     * - 기능: 최근 N개의 평균 errorDistance를 기반으로,
     *        감도를 0.1~0.3 단위로 낮추는 추천 문구를 반환합니다.
     */
    @GetMapping("/recommend")
    public ResponseEntity<SensitivityRecommendationResponse> recommend(
            @RequestParam(defaultValue = "10") int limit
    ) {
        SensitivityRecommendationResponse response = sensitivityService.recommendFromRecentSessions(limit);
        return ResponseEntity.ok(response);
    }
}

