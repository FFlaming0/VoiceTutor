package tech.fflamingo.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class GatewayApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void testUUID() {
        System.out.println(UUID.randomUUID());
    }
}
