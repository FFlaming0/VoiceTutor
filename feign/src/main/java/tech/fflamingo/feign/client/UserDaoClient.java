package tech.fflamingo.feign.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.common.dto.UserInfoWithPassword;
import tech.fflamingo.common.entity.ResultResponse;
import tech.fflamingo.feign.config.FeignConfig;

import java.util.List;


/**
 *
 * @description FeignClient - dao-user-server
 * @author FFlamingO
 * @date 2025-01-16 20:16:48
 * @version 1.0.0
 */
//@FeignClient(name = "dao-user-server", configuration = FeignConfig.class)
@FeignClient(name = "dao-user-server")
public interface UserDaoClient {

    @GetMapping("/dao/user/select")
    ResponseEntity<UserInfoDTO> getUser(@RequestParam Integer userId);

    @GetMapping("/dao/user/select/acc-cipher")
    ResponseEntity<UserInfoWithPassword> getUserInfoAndCipherByAccount(@RequestParam String account) throws JsonProcessingException;

    @GetMapping("/dao/user/select/accList")
    ResponseEntity<List<UserInfoDTO>> getAccList();

    @PostMapping("/dao/user/insert")
    ResponseEntity<String> insertUser(@RequestBody UserInfoWithPassword userInfoWithPassword);

    @PutMapping("/dao/user/update")
    ResponseEntity<String> updateUserInfo(@RequestBody UserInfoDTO userInfoDTO);

    @PutMapping("/dao/user/update/last_login")
    ResponseEntity<String> updateLoginTime(@RequestParam String userId);

    @PutMapping("/dao/user/update/password")
    String resetPass(@RequestParam String email, @RequestParam String password);
}
