package com.example.sensitivity.service;

import com.example.sensitivity.domain.SensitivitySession;
import com.example.sensitivity.dto.SensitivityLogRequest;
import com.example.sensitivity.dto.SensitivityRecommendationResponse;
import com.example.sensitivity.repository.SensitivitySessionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service // 비즈니스 로직을 담당하는 서비스 계층 빈입니다.
public class SensitivityService {

    private final SensitivitySessionRepository sensitivitySessionRepository;

    public SensitivityService(SensitivitySessionRepository sensitivitySessionRepository) {
        this.sensitivitySessionRepository = sensitivitySessionRepository;
    }

    /**
     * 두 좌표값 (x1, y1) 과 (x2, y2) 사이의 유클리드 거리(Euclidean distance)를 계산합니다.
     *
     * 수식: sqrt( (x2 - x1)^2 + (y2 - y1)^2 )
     *
     * @return 두 점 사이의 거리(오차)
     */
    public double calculateErrorDistance(double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        return Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2));
    }

    /**
     * 클라이언트가 보낸 감도 로그(좌표/응답시간)를 받아,
     * - errorDistance(오차 거리)를 계산하고
     * - DB에 저장합니다.
     */
    @Transactional
    public SensitivitySession logSensitivity(SensitivityLogRequest request) {
        double targetX = request.getTargetX();
        double targetY = request.getTargetY();
        double clickedX = request.getClickedX();
        double clickedY = request.getClickedY();

        // 목표 좌표와 실제 클릭 좌표 사이의 오차(거리)를 계산합니다.
        double errorDistance = calculateErrorDistance(targetX, targetY, clickedX, clickedY);

        // 계산된 오차와 응답 시간을 포함하여 세션 로그를 엔티티로 저장합니다.
        SensitivitySession session = new SensitivitySession(
                request.getUserName(),
                targetX,
                targetY,
                clickedX,
                clickedY,
                errorDistance,
                request.getResponseTime(),
                LocalDateTime.now()
        );

        return sensitivitySessionRepository.save(session);
    }

    /**
     * 추천 엔진(강화 버전)
     *
     * 요구사항 반영:
     * - errorDistance가 클수록 recommendedDelta가 "더 과감하게" 변하도록 가중치를 2배 높입니다.
     * - "현재 감도 유지"가 아니라, 사용자에게 "조금 더 낮추세요" 또는 "더 높이세요"가 확실히 보이게 합니다.
     *
     * 구현 전략(한글 주석으로 기준 명시):
     * - 오차(errorDistance)만으로는 “높여야 할지/낮춰야 할지” 방향성을 완벽히 알 수 없습니다(오차의 방향 정보가 없음).
     * - 그래서 보조 지표로 평균 반응시간(responseTime)을 함께 사용합니다.
     *   - 평균 반응시간이 빠른데(예: 280ms 이하) 오차가 크면 → 손이 너무 빠르게 움직여 과조정(감도↑) 가능성 → 감도 낮추기(-)
     *   - 평균 반응시간이 느린데(예: 450ms 이상) 오차가 크면 → 목표를 맞추기 위해 크게 움직이는 편(감도↓) 가능성 → 감도 올리기(+)
     *
     * delta 크기(가중치 2배):
     * - 기본 크기를 오차에 비례하는 연속 값으로 만들고, 최종적으로 2배를 적용한 뒤 상한/하한으로 클램핑합니다.
     * - 너무 큰 변화(예: 0.5 이상)는 일반적인 발로란트 감도 범위에서 과격할 수 있어 0.30으로 상한을 둡니다.
     */
    public SensitivityRecommendationResponse recommendSensitivityEnhanced(double averageErrorDistance, double averageResponseTimeMs) {
        // 1) 오차 크기 기반 기본 delta(연속 값)
        // - avgError가 커질수록 deltaMagnitude가 커집니다.
        // - 아래는 "픽셀 오차 20~120" 정도를 0.02~0.15 정도로 매핑한 뒤, 2배 가중치를 적용하는 형태입니다.
        final double baseMin = 0.02; // 너무 미세하면 체감이 안 되므로 최소 변화량
        final double baseMaxBeforeWeight = 0.15; // 2배 적용 전 최대치(= 0.30 상한을 만들기 위함)
        final double errorStart = 12.0;  // 오차가 이보다 작으면 '아주 정밀'로 간주
        final double errorEnd = 120.0;   // 오차가 이 이상이면 사실상 매우 큰 편으로 간주

        double t = (averageErrorDistance - errorStart) / (errorEnd - errorStart);
        t = Math.max(0.0, Math.min(1.0, t));
        double deltaMagnitude = baseMin + (baseMaxBeforeWeight - baseMin) * t;

        // 2) "가중치 2배" 적용 (요구사항)
        deltaMagnitude = deltaMagnitude * 2.0;

        // 3) 상한/하한 클램핑 (너무 과감하면 적응 비용이 큼)
        deltaMagnitude = Math.max(0.02, Math.min(0.30, deltaMagnitude));

        // 4) 방향성 판단(반응시간 기반 휴리스틱)
        // - 빠른데 오차가 큼: 과조정(감도↑) 가능성 → 감도 낮추기(-)
        // - 느린데 오차가 큼: 부족한 이동(감도↓) 가능성 → 감도 올리기(+)
        // - 아주 정밀(오차가 매우 작음): "조금 더" 빠르게/안정적으로 하기 위해 반응시간에 따라 소폭 조정
        final double fastRt = 280.0;
        final double slowRt = 450.0;

        final double delta;
        final String message;

        if (averageErrorDistance <= 12.0) {
            // 정확도가 매우 높으면 "유지" 대신, 반응시간 기반으로 아주 작은 튜닝을 제안합니다.
            // - 반응이 느리면(= 더 빨리 움직이고 싶을 수 있음) 감도를 +0.02 정도
            // - 반응이 이미 빠르면 안정성을 위해 감도를 -0.02 정도
            double tiny = 0.02;
            if (averageResponseTimeMs >= slowRt) {
                delta = +tiny;
                message = "분석 결과, 정확도가 매우 높지만 반응 속도가 느린 편입니다. 감도를 0.02 정도 올려 더 빠르게 맞춰보세요.";
            } else {
                delta = -tiny;
                message = "분석 결과, 정확도가 매우 높습니다. 안정성을 위해 감도를 0.02 정도 낮춰보는 것을 추천합니다.";
            }
        } else if (averageResponseTimeMs <= fastRt) {
            // 빠른데 오차가 크면: 과조정 가능성 → 감도 낮추기
            delta = -deltaMagnitude;
            message = String.format("분석 결과, 빠르게 움직이지만 타겟을 지나치는 경향이 있습니다. 감도를 %.2f 낮추는 것을 권장합니다.", deltaMagnitude);
        } else if (averageResponseTimeMs >= slowRt) {
            // 느린데 오차가 크면: 감도가 낮아 크게 움직이는 편일 수 있음 → 감도 올리기
            delta = +deltaMagnitude;
            message = String.format("분석 결과, 움직임이 느려 타겟에 늦게 맞는 경향이 있습니다. 감도를 %.2f 높이는 것을 권장합니다.", deltaMagnitude);
        } else {
            // 중간 구간은 기본적으로 '오버슈트'를 더 흔한 케이스로 보고 소폭 낮추기를 우선 추천
            delta = -deltaMagnitude;
            message = String.format("분석 결과, 오차가 누적되고 있습니다. 감도를 %.2f 정도 조정(우선 낮추기)해 보세요.", deltaMagnitude);
        }

        return new SensitivityRecommendationResponse(averageErrorDistance, delta, message);
    }

    /**
     * DB에 저장된 최근 N개의 로그를 가져와 평균 errorDistance를 계산한 뒤,
     * 위의 추천 로직(recommendSensitivityByAverageError)을 적용해 결과를 반환합니다.
     *
     * @param limit 최근 몇 건을 기준으로 평균을 낼지 (예: 10)
     */
    @Transactional(readOnly = true)
    public SensitivityRecommendationResponse recommendFromRecentSessions(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 200)); // 과도한 조회를 막기 위해 상한을 둡니다.

        List<SensitivitySession> recent = sensitivitySessionRepository.findByOrderByCreatedAtDesc(
                PageRequest.of(0, safeLimit)
        );

        if (recent.isEmpty()) {
            // 데이터가 없으면 추천 근거가 없으므로 안내 문구를 반환합니다.
            return new SensitivityRecommendationResponse(
                    0.0,
                    0.0,
                    "충분한 데이터가 없어 감도 추천을 제공할 수 없습니다. 몇 차례 더 플레이한 후 다시 시도해 주세요."
            );
        }

        double averageErrorDistance = recent.stream()
                .mapToDouble(SensitivitySession::getErrorDistance)
                .average()
                .orElse(0.0);

        // 평균 반응 시간도 함께 계산하여, "높이기/낮추기" 방향성 판단에 사용합니다.
        double averageResponseTimeMs = recent.stream()
                .mapToDouble(s -> s.getResponseTime() == null ? 0.0 : s.getResponseTime())
                .average()
                .orElse(0.0);

        return recommendSensitivityEnhanced(averageErrorDistance, averageResponseTimeMs);
    }
}

