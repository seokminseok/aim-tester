package com.example.sensitivity.dto;

/**
 * 감도 추천 결과를 클라이언트에 전달하기 위한 응답 DTO입니다.
 * - 평균 오차(averageErrorDistance): 추천 근거가 되는 수치
 * - recommendedDelta: 감도를 얼마나 조정할지(예: -0.2)
 * - message: 사용자에게 보여줄 자연어 추천 문구
 */
public class SensitivityRecommendationResponse {

    private double averageErrorDistance;
    private double recommendedDelta;
    private String message;

    public SensitivityRecommendationResponse(double averageErrorDistance, double recommendedDelta, String message) {
        this.averageErrorDistance = averageErrorDistance;
        this.recommendedDelta = recommendedDelta;
        this.message = message;
    }

    public double getAverageErrorDistance() {
        return averageErrorDistance;
    }

    public double getRecommendedDelta() {
        return recommendedDelta;
    }

    public String getMessage() {
        return message;
    }
}

