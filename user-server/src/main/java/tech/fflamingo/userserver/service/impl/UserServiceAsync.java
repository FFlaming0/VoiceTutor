package tech.fflamingo.userserver.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.common.enums.StatusEnum;
import tech.fflamingo.feign.client.UserDaoClient;
import tech.fflamingo.userserver.exception.BaseException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static tech.fflamingo.userserver.constant.RedisConstant.ACC_INFO_KRY;

/**
 *
 * @description 用户信息实现类 - 异步
 * @author FFlamingO
 * @date 2025-03-14 19:29:30
 * @version 1.0.0
 */
@Service
public class UserServiceAsync {

    @Resource
    private UserDaoClient userDaoClient;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ObjectMapper objectMapper;


    /**
     *
     * @deprecated 被消息队列异步取代
     * @description 异步更新登陆时间
     * @author FFlamingO
     * @date 2025-01-20 23:35:33
     * @param userId 用户id
     */
    @Deprecated
    @Async(value = "AccountThreadPoolExecutor")
    protected void setLoginTime(String userId) {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();

        CompletableFuture.runAsync(() -> {
            try {
                // 在异步线程中恢复上下文
                RequestContextHolder.setRequestAttributes(requestAttributes);
                // 调用Feign客户端
                userDaoClient.updateLoginTime(userId);
            } finally {
                RequestContextHolder.resetRequestAttributes();
            }
        });
    }

    /**
     *
     * @description 更新Redis中的acc表
     * @author FFlamingO
     * @date 2025-01-23 21:17:09
     */
    @Async(value = "AccountThreadPoolExecutor")
    @Scheduled(cron = "0 0/12 * * * ?")
    @PostConstruct
    public void updateAccList() throws JsonProcessingException {
        List<UserInfoDTO> accList = userDaoClient.getAccList().getBody();
        List<String> EmailList = new ArrayList<>();
        List<String> TelList = new ArrayList<>();
        List<String> UsernameList = new ArrayList<>();

        if (!(accList == null || accList.isEmpty())) {
            accList.forEach(acc -> {
                EmailList.add(acc.getEmail());
                TelList.add(acc.getTelephone());
                UsernameList.add(acc.getUsername());
            });
        }

        Map<String, List<String>> accMap = new HashMap<>(Map.of(
                "EmailList", EmailList,
                "TelList", TelList,
                "UsernameList", UsernameList
        ));

        stringRedisTemplate.opsForValue().set(ACC_INFO_KRY, objectMapper.writeValueAsString(accMap));
    }


}
