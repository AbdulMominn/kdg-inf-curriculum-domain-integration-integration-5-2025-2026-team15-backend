package com.banditgames.platform.backend;

import com.banditgames.platform.backend.infrastructure.TestContainerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestContainerConfig.class)
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }
}
