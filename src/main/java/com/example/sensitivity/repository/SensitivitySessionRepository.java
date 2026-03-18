package com.example.sensitivity.repository;

import com.example.sensitivity.domain.SensitivitySession;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 감도 세션 로그를 저장/조회하기 위한 JPA 리포지토리입니다.
 */
public interface SensitivitySessionRepository extends JpaRepository<SensitivitySession, Long> {

    /**
     * 최근 생성된 로그를 최신순으로 조회합니다.
     *
     * - Pageable을 사용하면 "최근 N개" 같은 형태로 유연하게 제한(limit)할 수 있습니다.
     * - 예: PageRequest.of(0, 10) -> 최근 10개
     */
    List<SensitivitySession> findByOrderByCreatedAtDesc(Pageable pageable);
}

