package com.safepath.kolkata;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SafePathApplicationTest {

    @Test
    @DisplayName("Context loads successfully with all bean dependencies, security filters, and safety scoring provider")
    void contextLoads() {
        // Verifies Spring context initializes properly
    }
}
