package tech.fflamingo.historyserver.config;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *
 * @description 消息队列配置类
 * @author FFlamingO
 * @date 2025-03-20 20:07:46
 * @version 1.0.0
 */
@Configuration
public class RabbitMQConfig {

    /**
     *
     * @description 使用Jackson作为消息队列中的序列化工具
     * @author FFlamingO
     * @date 2025-03-20 19:28:47
     * @return Jackson序列化转换器
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
 
}
