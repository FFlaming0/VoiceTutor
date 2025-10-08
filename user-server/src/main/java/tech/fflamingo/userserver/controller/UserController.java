package tech.fflamingo.userserver.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.common.entity.ResultResponse;
import tech.fflamingo.userserver.service.UserService;

/**
 *
 * @description 接收 User 请求
 * @author FFlamingO
 * @date 2025-01-16 11:12:14
 * @version 1.0.0
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;


    /**
     *
     * @description 获取当前登录的用户信息
     * @author FFlamingO
     * @date 2025-01-16 16:06:44
     * @return 统一响应结果
     */
    @GetMapping("/info")
    public ResponseEntity<UserInfoDTO> userInfo() throws JsonProcessingException {
        return ResponseEntity.ok().body(userService.getUserInfo());
    }

    /**
     *
     * @description 更新用户信息
     * @author FFlamingO
     * @date 2025-01-16 16:36:44
     * @param userInfoDTO 用户信息实体类
     * @return 统一响应结果
     */
    @PutMapping("/update")
    public ResponseEntity<?> reloadUserInfo(@RequestBody UserInfoDTO userInfoDTO) throws JsonProcessingException {
        return ResponseEntity.ok().body(userService.uploadUserInfo(userInfoDTO));
    }

}
