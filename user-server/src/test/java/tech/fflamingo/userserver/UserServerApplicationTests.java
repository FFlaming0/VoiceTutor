package tech.fflamingo.userserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Random;
import java.util.UUID;

@SpringBootTest
class UserServerApplicationTests {

    @Test
    void contextLoads() {
    }


    @Test
    void testUuid() {
        System.out.println(UUID.randomUUID());
        String uuid = UUID.randomUUID().toString();

        String after = uuid.split("-")[0] + uuid.split("-")[1] + uuid.split("-")[2]
                + uuid.split("-")[3] + uuid.split("-")[4];
        System.out.println(after);
    }
}
