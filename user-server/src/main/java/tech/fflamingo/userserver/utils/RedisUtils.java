package tech.fflamingo.userserver.utils;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.common.enums.StatusEnum;
import tech.fflamingo.userserver.dto.RedisUserInfo;
import tech.fflamingo.userserver.exception.BaseException;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static tech.fflamingo.userserver.constant.RedisConstant.*;

/**
 *
 * @description Redis工具类
 * @author FFlamingO
 * @date 2025-02-08 17:27:28
 * @version 1.0.0
 */
@Component
public class RedisUtils {

    /**
     *
     * @description 登陆操作时将用户信息存入redis
     * @author FFlamingO
     * @date 2025-02-08 17:28:10
     * @param userInfoDTO 用户信息实体类
     * @param redisTemplate RedisTemplate
     * @param stringRedisTemplate StringRedisTemplate
     * @param jwtUtils JWT工具类
     * @return 生成的token
     */
    public static String loginUser2Redis(UserInfoDTO userInfoDTO, RedisTemplate<String, String> redisTemplate,
                                         StringRedisTemplate stringRedisTemplate, JWTUtils jwtUtils, ObjectMapper objectMapper) {
        // 查询redis中是否存在当前用户登录信息，有则直接返回
        RedisUserInfo redisUserInfo;
        Set<String> keys = redisTemplate.keys(LOGIN_USER_KEY + "*");
        if (keys != null) {
            for (String key: keys) {
                String userJson = stringRedisTemplate.opsForValue().get(key);
                try {
                    redisUserInfo = objectMapper.readValue(userJson, RedisUserInfo.class);
                } catch (JsonProcessingException e) {
                    continue;
                }

                if (userInfoDTO.equals(redisUserInfo.getUserInfoDTO())) {
                    return redisUserInfo.getJwt();
                }
            }
        }

        // 用户信息保存至redis
        Map<String, Object> userMap = convertEntityToMap(userInfoDTO);
        String token = jwtUtils.generateJwt(userMap);

        String tokenKey = LOGIN_USER_KEY + userInfoDTO.getUserId();

        try {
            stringRedisTemplate.opsForValue().set(tokenKey,
                    objectMapper.writeValueAsString(new RedisUserInfo(userInfoDTO, token)));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        stringRedisTemplate.expire(tokenKey, 12, TimeUnit.HOURS);

        return token;
    }

    /**
     *
     * @description 拦截器中获取Redis中存储的用户
     * @author FFlamingO
     * @date 2025-02-08 17:28:32
     * @param token jwt
     * @param stringRedisTemplate StringRedisTemplate
     * @return 用户信息
     */
    public static UserInfoDTO getUserInfoInRedis(String token, StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper) {
        if (!StringUtils.hasLength(token)) {
            throw new BaseException(StatusEnum.NOT_LOGIN);
        }

        // 获取Redis中存储的用户
        String userJson = stringRedisTemplate.opsForValue().get(LOGIN_USER_KEY + token);
        if (userJson == null) {
            throw new BaseException(StatusEnum.NOT_LOGIN);
        }

        // JSON解析失败提示未登录
        UserInfoDTO userInfoDTO = null;
        try {
            userInfoDTO = objectMapper.readValue(userJson, UserInfoDTO.class);
        } catch (JsonProcessingException e) {
            throw new BaseException(StatusEnum.NOT_LOGIN);
        }
//        Map<String, Object> userMap = JSON.parseObject(userJson);
        if (userInfoDTO == null) {
            throw new BaseException(StatusEnum.NOT_LOGIN);
        }

        return userInfoDTO;
    }

    /**
     *
     * @description 实体类转Map
     * @author FFlamingO
     * @date 2025-02-08 17:38:51
     * @param entity 实体类
     * @return map
     */
    public static Map<String, Object> convertEntityToMap(Object entity) {
        Map<String, String> map_origin = null;
        try {
            map_origin = BeanUtils.describe(entity);
            map_origin.remove("class"); // 移除不必要的class属性
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            e.printStackTrace();
        }

        return new HashMap<>(map_origin);
    }


}
