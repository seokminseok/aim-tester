# 게임 감도 분석 엔진 (Spring Boot 3.x)

이 프로젝트는 유저의 조준 로그(목표 좌표/클릭 좌표/응답 시간)를 저장하고,
평균 오차(`errorDistance`)를 기준으로 감도 조정(0.1~0.3 단위) 추천 문구를 제공하는 예시 구현입니다.

## 실행 준비

- Java 17 이상
- MySQL 8.x

## 설정

- `src/main/resources/application.yml`에서 DB 접속 정보를 환경에 맞게 수정하세요.

## 실행

```bash
./gradlew bootRun
```

## API

- `POST /api/v1/sensitivity/log`
  - 좌표/응답 시간을 받아 오차를 계산하여 DB에 저장합니다.

- `GET /api/v1/sensitivity/recommend?limit=10`
  - 최근 `limit`개의 평균 오차를 기준으로 감도 조정 추천 문구를 반환합니다.

