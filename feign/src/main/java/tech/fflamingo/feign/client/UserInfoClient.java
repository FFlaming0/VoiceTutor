package tech.fflamingo.feign.client;


import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.common.entity.ResultResponse;
import tech.fflamingo.feign.config.FeignConfig;

/**
 *
 * @description FeignClient - user-server
 * @author FFlamingO
 * @date 2025-02-04 18:21:11
 * @version 1.0.0
 */
@FeignClient(name = "user-server")
public interface UserInfoClient {

    @GetMapping("/info")
    ResponseEntity<UserInfoDTO> userInfo() throws JsonProcessingException;

}
