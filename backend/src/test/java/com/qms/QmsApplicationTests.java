package com.qms;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 컨텍스트 로딩 + Flyway 마이그레이션(H2 MySQL 모드) 검증.
 */
@SpringBootTest
@ActiveProfiles("test")
class QmsApplicationTests {

    @Test
    void contextLoads() {
        // 스프링 컨텍스트가 정상 기동하면 통과.
    }
}
