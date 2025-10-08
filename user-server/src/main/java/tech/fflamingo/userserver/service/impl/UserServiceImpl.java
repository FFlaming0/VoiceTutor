package tech.fflamingo.userserver.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.common.dto.UserInfoWithPassword;
import tech.fflamingo.common.enums.StatusEnum;
import tech.fflamingo.common.utils.RegexUtils;
import tech.fflamingo.feign.client.FileManageClient;
import tech.fflamingo.feign.client.UserDaoClient;
import tech.fflamingo.userserver.dto.IdentifyDTO;
import tech.fflamingo.userserver.dto.RedisUserInfo;
import tech.fflamingo.userserver.exception.BaseException;
import tech.fflamingo.userserver.service.UserService;
import tech.fflamingo.userserver.utils.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static tech.fflamingo.common.Constant.PathConstant.AVATAR;
import static tech.fflamingo.common.entity.User.*;
import static tech.fflamingo.common.enums.LoginEnum.*;
import static tech.fflamingo.userserver.constant.RedisConstant.*;

/**
 *
 * @description User 实现层 - 同步
 * @author FFlamingO
 * @date 2025-01-16 11:13:34
 * @version 1.0.0
 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private HttpServletRequest request;

    @Resource
    private UserDaoClient userDaoClient;
    @Resource
    private UserServiceAsync userServiceAsync;
    @Resource
    private JWTUtils jwtUtils;
    @Resource
    private MailUtils mailUtils;
    @Resource
    private JavaMailSender sender;
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RabbitTemplate rabbitTemplate;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private FileManageClient fileManageClient;


    private static final int ACC_EMAIL = 0;
    private static final int ACC_TEL = 1;
    private static final int ACC_USERNAME = 2;

    private static final Integer REGISTER = 0;
    private static final Integer LOGIN = 1;
    private static final Integer RESET = 2;



    @Override
    public UserInfoDTO getUserInfo() throws JsonProcessingException {
        String userId = request.getHeader("X-User-Id");

        // 获取Redis中存储的用户信息
        RedisUserInfo redisUserInfo = objectMapper.readValue(
                stringRedisTemplate.opsForValue().get(LOGIN_USER_KEY + userId), RedisUserInfo.class
        );

        return redisUserInfo.getUserInfoDTO();
    }

    @Override
    public UserInfoDTO uploadUserInfo(UserInfoDTO newUserInfo) throws JsonProcessingException {
        String userId = request.getHeader("X-User-Id");
        String avatarTempPath = newUserInfo.getAvatar();

        ResponseEntity<String> response = fileManageClient.moveOSS(avatarTempPath, AVATAR);
        if (response.getStatusCode().value() != 200)
            throw new RuntimeException();

        String avatarPath = response.getBody();

        newUserInfo.setUserId(userId);
        newUserInfo.setAvatar(avatarPath);

        String jwt = request.getHeader("token");

        // 更新Redis中存储的用户信息
        stringRedisTemplate.opsForValue()
                .set(
                        LOGIN_USER_KEY + userId,
                        objectMapper.writeValueAsString(new RedisUserInfo(newUserInfo, jwt))
                );
        stringRedisTemplate.expire(LOGIN_USER_KEY + userId, 12, TimeUnit.HOURS);

        rabbitTemplate.convertAndSend("fuchuang.direct", "updateUserInfo", newUserInfo);
//        userDaoClient.updateUserInfo(newUserInfo);
        userServiceAsync.updateAccList();

        return newUserInfo;
    }

    @Override
    public Map<Boolean, String> login(IdentifyDTO identifyDTO) throws JsonProcessingException {
        String account = identifyDTO.getAccount();
        int accType = -1;
        if (RegexUtils.isEmailValid(account)) {
            accType = ACC_EMAIL;
        } else if (RegexUtils.isPhoneValid(account)) {
            accType = ACC_TEL;
        } else if (RegexUtils.isUsernameValid(account)) {
            accType = ACC_USERNAME;
        } else {
            return new HashMap<>(Map.of(false, ""));
        }

        // 检查账号是否注册
        List<String> accList = getAccountList(stringRedisTemplate, objectMapper, accType);
        boolean isRegistered = false;
        if (accList != null) {
            for (String acc : accList) {
                if (identifyDTO.getAccount().equals(acc)) {
                    isRegistered = true;
                    break;
                }
            }
        }
        if (!isRegistered) {
            return ACC_NOT_FOUND.loginEnum2Map();
        }

        ResponseEntity<UserInfoWithPassword> response = userDaoClient.getUserInfoAndCipherByAccount(identifyDTO.getAccount());
        if (!response.getStatusCode().equals(HttpStatus.OK))
            return new HashMap<>(Map.of(false, "false"));

        UserInfoWithPassword userInfo = response.getBody();
        if (userInfo == null)
            return ACC_NOT_FOUND.loginEnum2Map();

        if (identifyDTO.getIsAuth()) {
            // 校验验证码
            String auth = identifyDTO.getAuthCode();
            if (!RegexUtils.isAuthValid(auth)) {
                return AUTH_ERROR.loginEnum2Map();
            }

            // 获取redis中存储的验证码
            String cacheAuth = stringRedisTemplate.opsForValue().get(LOGIN_AUTH_KEY + account);
            if (cacheAuth == null || !cacheAuth.equals(auth)) {
                return AUTH_ERROR.loginEnum2Map();
            }
        } else {
            String password = identifyDTO.getPassword();
            String ciphertext = userInfo.getPassword();
            int cipherLength = ciphertext.length();
            if (!RegexUtils.isPasswordValid(password) || !PBKDF2Utils.authenticate(
                    password, ciphertext.substring(0, cipherLength - 32), ciphertext.substring(cipherLength - 32)
            )) {
                return PASSWORD_ERROR.loginEnum2Map();
            }
        }

        UserInfoDTO userInfoDTO = userInfo.getUserInfoDTO();
        // 设置最近登录时间
        rabbitTemplate.convertAndSend("fuchuang.direct", "updateLoginTime", userInfoDTO.getUserId());
//        userServiceAsync.setLoginTime(userInfoDTO.getUserId());

        String token = RedisUtils.loginUser2Redis(userInfoDTO, redisTemplate, stringRedisTemplate, jwtUtils, objectMapper);

        // 返回token
        return new HashMap<>(Map.of(true, token));
    }

    @Override
    public Map<Boolean, String> register(IdentifyDTO identify) {
        if (!identify.getIsAuth()) {
            // 注册阶段一定要认证验证码
            return BUSY.loginEnum2Map();
        }

        // 判断账号是否合法
        int isValid = -1;
        String account = identify.getAccount();
        if (RegexUtils.isEmailValid(account)) {
            isValid = ACC_EMAIL;
        } else if (RegexUtils.isPhoneValid(account)) {
            isValid = ACC_TEL;
        } else if (RegexUtils.isUsernameValid(account)) {
            isValid = ACC_USERNAME;
        } else {
            return new HashMap<>(Map.of(false, ""));
        }

        if (isValid == -1) {
            return ACC_INVALID.loginEnum2Map();
        }

        // 判断验证码是否正确
        String cacheAuth = stringRedisTemplate.opsForValue().get(REGISTER_AUTH_KEY + account);
        if (!(cacheAuth != null
                && RegexUtils.isAuthValid(identify.getAuthCode())
                && cacheAuth.equals(identify.getAuthCode()))) {
            return AUTH_ERROR.loginEnum2Map();
        }

        // 查询账号否已被注册过
        List<String> accounts = getAccountList(stringRedisTemplate, objectMapper, isValid);
        if (accounts != null) {
            for (String acc : accounts) {
                if (account.equals(acc)) {
                    return ACC_DUPLICATED.loginEnum2Map();
                }
            }
        }

        if (identify.getPassword() != null && !RegexUtils.isPasswordValid(identify.getPassword()))
            return PASSWORD_INVALID.loginEnum2Map();

        String salt = PBKDF2Utils.generateSalt();
        String encryptedPassword = identify.getPassword() == null || identify.getPassword().isEmpty() || identify.getPassword().isBlank() ?
                PBKDF2Utils.getEncryptedPassword(DEFAULT_PASSWORD, salt) :
                PBKDF2Utils.getEncryptedPassword(identify.getPassword(), salt);

        // 注册
        String uuid = UUID.randomUUID().toString();
        String[] uuids = uuid.split("-");
        String userId = String.join("", uuids);

        UserInfoDTO newUser = new UserInfoDTO(
                userId,
                DEFAULT_USERNAME_PREFIX + uuids[1] + uuids[4],
                null,
                null,
                DEFAULT_AVATAR,
                null
        );
        switch (isValid) {
            case 0: newUser.setEmail(account); break;
            case 1: newUser.setTelephone(account); break;
            default: break;
        }

        insertUser(newUser, encryptedPassword + salt);

        String token = RedisUtils.loginUser2Redis(newUser, redisTemplate, stringRedisTemplate, jwtUtils, objectMapper);

//        // 返回token
        return new HashMap<>(Map.of(true, token));
    }

    @Override
    public Map<Boolean, String> resetPass(IdentifyDTO identify) {
        String account = identify.getAccount();

        boolean isRegistered = false;
        // 查询账号否已被注册过
        List<String> accounts = getAccountList(stringRedisTemplate, objectMapper, ACC_EMAIL);
        if (accounts != null) {
            isRegistered = accounts.stream().anyMatch(account::equals);
        }
        if (!isRegistered)
            return ACC_NOT_FOUND.loginEnum2Map();

        if (identify.getPassword() == null || identify.getPassword().isEmpty())
            return PASSWORD_NULL.loginEnum2Map();

        if (!RegexUtils.isPasswordValid(identify.getPassword()))
            return PASSWORD_INVALID.loginEnum2Map();

        // 判断验证码是否正确
        String cacheAuth = stringRedisTemplate.opsForValue().get(RESET_AUTH_KEY + account);
        if (!(cacheAuth != null
                && RegexUtils.isAuthValid(identify.getAuthCode())
                && cacheAuth.equals(identify.getAuthCode()))) {
            return AUTH_ERROR.loginEnum2Map();
        }

        String salt = PBKDF2Utils.generateSalt();
        String encryptedPassword = PBKDF2Utils.getEncryptedPassword(identify.getPassword(), salt);

        String userId = userDaoClient.resetPass(account, encryptedPassword + salt);
        stringRedisTemplate.delete(LOGIN_USER_KEY + userId);

        // 返回token
        return new HashMap<>(Map.of(true, "密码重置成功"));
    }

    private static List<String> getAccountList(StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper, Integer accType) {
        String accInfoJson = stringRedisTemplate.opsForValue().get(ACC_INFO_KRY);
        Map<String, List<String>> accInfo = Optional.ofNullable(accInfoJson)
                .map(jsonContent -> {
                    try {
                        return objectMapper.readValue(jsonContent, new TypeReference<Map<String, List<String>>>() {});
                    } catch (JsonProcessingException e) {
                        throw  new RuntimeException();
                    }
                })
                .orElse(null);
        return !(accInfo == null || accInfo.isEmpty()) ?
                switch (accType) {
                    case 0 -> accInfo.get("EmailList");
                    case 1 -> accInfo.get("TelList");
                    case 2 -> accInfo.get("UsernameList");
                    default -> null;
                } : null;
    }



    /**
     *
     * @description 创建新用户
     * @author FFlamingO
     * @date 2025-01-23 20:57:05
     * @param newUser 新用户信息
     * @param password 密码
     */
//    @Async(value = "AccountThreadPoolExecutor")
    private void insertUser(UserInfoDTO newUser, String password) {
        UserInfoWithPassword userInfoWithPassword = new UserInfoWithPassword(newUser, password);
        userDaoClient.insertUser(userInfoWithPassword);
        try {
            userServiceAsync.updateAccList();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean sendAuth(String account, Integer type, int accType) throws Exception {
        // 生成随机验证码
        String auth = mailUtils.authGenerator(6);
        if (!auth.isEmpty() && auth.charAt(0) == '0') {
            Random rand = new Random();
            int replacement = rand.nextInt(9) + 1;
            auth = replacement + auth.substring(1);
        }
        String prefix;

        if (type.equals(LOGIN)) {
            prefix = LOGIN_AUTH_KEY;
            stringRedisTemplate.opsForValue()
                    .set(prefix + account, auth, AUTH_TTL, TimeUnit.MINUTES);
        } else if (type.equals(RESET)) {
            prefix = RESET_AUTH_KEY;
            stringRedisTemplate.opsForValue()
                    .set(prefix + account, auth, AUTH_TTL, TimeUnit.MINUTES);
        } else if (type.equals(REGISTER)) {
            prefix = REGISTER_AUTH_KEY;
            stringRedisTemplate.opsForValue()
                    .set(prefix + account, auth, AUTH_TTL, TimeUnit.MINUTES);
        } else
            throw new BaseException(StatusEnum.BUSY);

        if (accType == ACC_EMAIL) {
            // 设置邮件信息 发送验证码
            MimeMessage mimeMessage = sender.createMimeMessage();
            mailUtils.mailSetter(mimeMessage, account, auth, prefix);

            // 发送
            sender.send(mimeMessage);
        } else if (accType == ACC_TEL) {
            // TODO 手机短信验证码

        }

        return true;
    }
}
