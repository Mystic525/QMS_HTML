package com.qms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 통합 자동차 QMS 백엔드 진입점.
 *
 * 개발 원칙(작업지시서 기준):
 * - 내부 영구 ID 사용 / 고객 품번·Rev·EO/ECN 은 별도 엔티티
 * - SAP/MES/ERP 운영 DB 직접 쓰기 금지 (Integration Layer + Adapter)
 * - 모든 변경은 Audit Trail 로 보존
 */
@SpringBootApplication
@EnableJpaAuditing
public class QmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(QmsApplication.class, args);
    }
}
