package tech.fflamingo.userserver;


import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import tech.fflamingo.userserver.service.impl.UserServiceAsync;

@SpringBootTest
public class UpdateUserInfo {

    @Resource
    private UserServiceAsync userServiceAsync;

    @Test
    void contextLoads() {
    }

    @Test
    void updateUserInfoRedis() {
        try {
            userServiceAsync.updateAccList();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
