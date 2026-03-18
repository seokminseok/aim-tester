package com.example.sensitivity.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity // 이 클래스가 JPA 엔티티(= DB 테이블과 매핑되는 객체)임을 의미합니다.
@Table(name = "sensitivity_session") // 실제 DB 테이블명을 명시합니다.
public class SensitivitySession {

    @Id // 기본키(PK) 필드임을 표시합니다.
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL의 AUTO_INCREMENT 전략을 사용합니다.
    private Long id;

    @Column(name = "user_name", nullable = false, length = 50) // 유저 이름은 필수이며, 길이를 적당히 제한합니다.
    private String userName;

    @Column(name = "target_x", nullable = false) // 목표(타겟) X 좌표
    private Double targetX;

    @Column(name = "target_y", nullable = false) // 목표(타겟) Y 좌표
    private Double targetY;

    @Column(name = "clicked_x", nullable = false) // 실제 클릭 X 좌표
    private Double clickedX;

    @Column(name = "clicked_y", nullable = false) // 실제 클릭 Y 좌표
    private Double clickedY;

    @Column(name = "error_distance", nullable = false) // 목표 좌표와 실제 클릭 좌표 간의 거리(오차, 픽셀 단위)
    private Double errorDistance;

    @Column(name = "response_time", nullable = false) // 타겟 생성 후 클릭까지 걸린 시간(예: ms 단위)
    private Long responseTime;

    @Column(name = "created_at", nullable = false) // 레코드 생성 시각
    private LocalDateTime createdAt;

    protected SensitivitySession() {
        // JPA는 리플렉션으로 객체를 생성하므로 기본 생성자가 필요합니다.
    }

    public SensitivitySession(
            String userName,
            Double targetX,
            Double targetY,
            Double clickedX,
            Double clickedY,
            Double errorDistance,
            Long responseTime,
            LocalDateTime createdAt
    ) {
        this.userName = userName;
        this.targetX = targetX;
        this.targetY = targetY;
        this.clickedX = clickedX;
        this.clickedY = clickedY;
        this.errorDistance = errorDistance;
        this.responseTime = responseTime;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public Double getTargetX() {
        return targetX;
    }

    public Double getTargetY() {
        return targetY;
    }

    public Double getClickedX() {
        return clickedX;
    }

    public Double getClickedY() {
        return clickedY;
    }

    public Double getErrorDistance() {
        return errorDistance;
    }

    public Long getResponseTime() {
        return responseTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

