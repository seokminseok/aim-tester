package com.example.sensitivity.dto;

/**
 * 클라이언트가 서버로 전송하는 "감도 측정 로그" 요청 바디 DTO입니다.
 * - 목표 좌표(targetX, targetY)
 * - 실제 클릭 좌표(clickedX, clickedY)
 * - 클릭까지 걸린 시간(responseTime)
 */
public class SensitivityLogRequest {

    private String userName;   // 유저 구분을 위한 이름/ID
    private Double targetX;    // 목표 X
    private Double targetY;    // 목표 Y
    private Double clickedX;   // 클릭 X
    private Double clickedY;   // 클릭 Y
    private Long responseTime; // 타겟 생성 후 클릭까지 걸린 시간(예: ms)

    public SensitivityLogRequest() {
        // JSON 역직렬화를 위해 기본 생성자가 필요합니다.
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Double getTargetX() {
        return targetX;
    }

    public void setTargetX(Double targetX) {
        this.targetX = targetX;
    }

    public Double getTargetY() {
        return targetY;
    }

    public void setTargetY(Double targetY) {
        this.targetY = targetY;
    }

    public Double getClickedX() {
        return clickedX;
    }

    public void setClickedX(Double clickedX) {
        this.clickedX = clickedX;
    }

    public Double getClickedY() {
        return clickedY;
    }

    public void setClickedY(Double clickedY) {
        this.clickedY = clickedY;
    }

    public Long getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Long responseTime) {
        this.responseTime = responseTime;
    }
}

