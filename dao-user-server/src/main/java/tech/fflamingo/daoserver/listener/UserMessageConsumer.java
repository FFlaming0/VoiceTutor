package tech.fflamingo.daoserver.listener;

import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.daoserver.mapper.UserDaoMapper;

import java.time.LocalDateTime;

@Component
public class UserMessageConsumer {

    @Resource
    private UserDaoMapper userDaoMapper;


    /**
     *
     * @description 消息队列异步通信 - 更新用户登录时间
     * @author FFlamingO
     * @date 2025-03-21 17:21:29
     * @param userId 用户ID
     */
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "direct.userQueue"),
            exchange = @Exchange(name = "fuchuang.direct"),
            key = {"updateLoginTime"}
    ))
    public void listenUserDirectQueueUpdateLoginTime(String userId) {
        userDaoMapper.updateLoginTimeByUserId(userId, LocalDateTime.now());
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "direct.userQueue"),
            exchange = @Exchange(name = "fuchuang.direct"),
            key = {"updateUserInfo"}
    ))
    public void listenUserDirectQueueUpdateUserInfo(UserInfoDTO newUserInfo) {
        userDaoMapper.updateUser(newUserInfo);
    }

}
