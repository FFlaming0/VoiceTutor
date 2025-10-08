package tech.fflamingo.daoserver.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.common.dto.UserInfoWithPassword;
import tech.fflamingo.common.entity.ResultResponse;
import tech.fflamingo.common.entity.User;
import tech.fflamingo.daoserver.mapper.UserDaoMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @description User实体的 DAO 层
 * @author FFlamingO
 * @date 2025-01-16 19:09:39
 * @version 1.0.0
 */
@RestController
@RequestMapping("/dao/user")
public class UserDaoController {

    @Resource
    private UserDaoMapper userDaoMapper;


    /**
     *
     * @description 根据UserId获取用户信息
     * @author FFlamingO
     * @date 2025-02-08 16:45:37
     * @param userId 用户id
     * @return userId对应的用户信息
     */
    @GetMapping("/select")
    public ResponseEntity<UserInfoDTO> getUser(@RequestParam Integer userId) {
        User user = userDaoMapper.selectUserByUserId(userId);
        return ResponseEntity.ok().body(new UserInfoDTO(user));
    }

    /**
     *
     * @description 获取用户信息(含密码)
     * @author FFlamingO
     * @date 2025-02-08 16:47:03
     * @param account 登录账号( Email | Telephone | Username )
     * @return 账号对应的用户信息和密码
     */
    @GetMapping("/select/acc-cipher")
    public ResponseEntity<UserInfoWithPassword> getUserInfoAndCipherByAccount(@RequestParam String account) {
        User user = userDaoMapper.selectUserInfoAndCipher(account);
        return ResponseEntity.ok().body(new UserInfoWithPassword(
                new UserInfoDTO(user), user.getPassword()
        ));
    }

    /**
     *
     * @description 获取账号列表
     * @author FFlamingO
     * @date 2025-02-08 16:47:50
     * @return 包含全部账号信息的UserInfoDTO集合
     */
    @GetMapping("/select/accList")
    public ResponseEntity<List<UserInfoDTO>> getAccList() {
        List<User> users = userDaoMapper.selectAccounts();
        List<UserInfoDTO> userInfos = new ArrayList<>();
        users.forEach(user -> userInfos.add(new UserInfoDTO(user)));
        return ResponseEntity.ok().body(userInfos);
    }


    /**
     *
     * @description 新增用户
     * @author FFlamingO
     * @date 2025-03-14 16:51:20
     * @param userInfoWithPassword 携带Password的用户信息实体类
     * @return 统一响应结果(包含新增用户的user_id)
     */
    @PostMapping("/insert")
    public ResponseEntity<String> insertUser(@RequestBody UserInfoWithPassword userInfoWithPassword) {
        User user = new User(userInfoWithPassword.getUserInfoDTO());
        user.setPassword(userInfoWithPassword.getPassword());
        userDaoMapper.insertUser(user);
        return ResponseEntity.ok().body(user.getUserId());
    }

    /**
     *
     * @description 修改用户信息
     * @author FFlamingO
     * @date 2025-02-08 16:51:34
     * @param userInfoDTO 包含修改后信息的实体类
     * @return 统一响应结果
     */
    @PutMapping("/update")
    public ResponseEntity<String> updateUserInfo(@RequestBody UserInfoDTO userInfoDTO) {
        userDaoMapper.updateUser(userInfoDTO);
        return ResponseEntity.ok().build();
    }

    /**
     *
     * @description 更新登陆时间
     * @author FFlamingO
     * @date 2025-02-08 16:52:32
     * @param userId 用户id
     * @return 统一响应结果
     */
    @PutMapping("/update/last_login")
    public ResponseEntity<String> updateLoginTime(@RequestParam String userId) {
        userDaoMapper.updateLoginTimeByUserId(userId, LocalDateTime.now());
        return ResponseEntity.ok().build();
    }

    /**
     *
     * @description 修改用户密码
     * @author FFlamingO
     * @date 2025-03-16 15:01:40
     * @param email 用户账号
     * @param password 新密码
     * @return 修改的用户id
     */
    @PutMapping("/update/password")
    public String resetPass(@RequestParam String email, @RequestParam String password) {
        userDaoMapper.updatePassword(email, password);
        return userDaoMapper.selectUserId(email);
    }

}
