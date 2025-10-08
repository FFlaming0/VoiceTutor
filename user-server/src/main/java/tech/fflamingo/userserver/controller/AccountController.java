package tech.fflamingo.userserver.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.fflamingo.userserver.dto.IdentifyDTO;
import tech.fflamingo.userserver.service.UserService;
import tech.fflamingo.common.utils.RegexUtils;

import java.util.Map;

/**
 *
 * @description 账号操作 - controller
 * @author FFlamingO
 * @date @date 2025-01-16 11:12:14
 * @version 1.0.0
 */
@RestController
@RequestMapping("/account")
public class AccountController {

    @Resource
    private UserService userService;


    /**
     *
     * @description 用户登录，支持使用用户名、邮箱、手机号登录，用户名登录不能使用验证码
     * @author FFlamingO
     * @date 2025-01-17 13:38:50
     * @param identifyDTO 身份认证实体类
     * @return 统一响应结果 包含jwt令牌
     */
    @PostMapping("/login")
    public ResponseEntity<String> userLogin(@RequestBody IdentifyDTO identifyDTO) throws JsonProcessingException {
        System.out.println(RegexUtils.isUsernameValid(identifyDTO.getAccount()));
        if (!(RegexUtils.isPhoneValid(identifyDTO.getAccount()) ||
                RegexUtils.isEmailValid(identifyDTO.getAccount()) ||
                RegexUtils.isUsernameValid(identifyDTO.getAccount()))) {
            return ResponseEntity.badRequest().body("账号格式不正确");
        }
        Map<Boolean, String> tokenMap = userService.login(identifyDTO);
        return tokenMap.get(true) != null ?
                ResponseEntity.ok().body(tokenMap.get(true)) : ResponseEntity.badRequest().body(tokenMap.get(false));
    }

    /**
     *
     * @description 用户注册，支持邮箱、手机号注册
     * @author FFlamingO
     * @date 2025-02-03 11:01:36
     * @param identifyDTO 身份认证实体类
     * @return 统一响应结果 包含jwt令牌
     * @throws JsonProcessingException
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody IdentifyDTO identifyDTO) throws JsonProcessingException {
        identifyDTO.setIsAuth(true);
        Map<Boolean, String> tokenMap = userService.register(identifyDTO);
        return tokenMap.get(true) != null ?
                ResponseEntity.ok().body(tokenMap.get(true)) : ResponseEntity.badRequest().body(tokenMap.get(false));
    }

    /**
     *
     * @description 用户修改密码
     * @author FFlamingO
     * @date 2025-03-16 14:35:32
     * @param identifyDTO 身份认证实体类
     * @return 修改密码的消息 - 修改密码后需要重新登陆
     */
    @PutMapping("/reset")
    public ResponseEntity<String> resetPassword(@RequestBody IdentifyDTO identifyDTO) {
        if (RegexUtils.isEmailValid(identifyDTO.getAccount()))
            return ResponseEntity.badRequest().body("邮箱格式不正确");
        identifyDTO.setAccount(identifyDTO.getEmail());
        userService.resetPass(identifyDTO);
        return ResponseEntity.ok().build();
    }


    private static final Integer ACC_EMAIL = 0;
    private static final Integer ACC_TEL = 1;
    private static final Integer ACC_USERNAME = 2;


    /**
     *
     * @description 验证码
     * @author FFlamingO
     * @date 2025-02-03 11:10:48
     * @return 统一响应结果
     */
    @PostMapping("/auth")
    public ResponseEntity<String> authCode(@RequestParam String account,
                                           @RequestParam(required = false, defaultValue = "0") Integer type) {
        int accType;
        if (RegexUtils.isEmailValid(account)) {
            accType = ACC_EMAIL;
        } else if (RegexUtils.isPhoneValid(account)) {
            accType = ACC_TEL;
        } else if (RegexUtils.isUsernameValid(account)) {
            accType = ACC_USERNAME;
            return ResponseEntity.badRequest().body("使用验证码验证身份时不允许使用用户名作为账号");
        } else {
            return ResponseEntity.badRequest().body("请检查账号格式");
        }

        boolean success;
        try {
            success = userService.sendAuth(account, type, accType);
        } catch (Exception e) {
            return new ResponseEntity<>(
                    "验证码发送失败，请稍后重试",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }

        return success ? ResponseEntity.ok().build() : new ResponseEntity<>("验证码发送失败，请稍后重试", HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
