package com.example.sensitivity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // Spring Boot 애플리케이션의 시작점(컴포넌트 스캔/자동 설정 활성화)입니다.
public class SensitivityEngineApplication {

    public static void main(String[] args) {
        // Spring Boot 애플리케이션을 실행합니다.
        SpringApplication.run(SensitivityEngineApplication.class, args);
    }
}

