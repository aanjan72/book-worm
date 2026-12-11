package com.bookworm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.flyway.enabled=false",
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "bookworm.jwt.secret=test-secret-key-at-least-256-bits-long-for-testing-only",
    "bookworm.jwt.expiration-ms=86400000",
    "bookworm.jwt.refresh-expiration-ms=604800000"
})
class BookWormApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring application context starts correctly
    }
}
