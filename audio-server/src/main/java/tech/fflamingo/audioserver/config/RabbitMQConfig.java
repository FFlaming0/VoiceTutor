package tech.fflamingo.audioserver.config;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.EnableWebFlux;

/**
 *
 * @description RabbitMQ配置类
 * @author FFlamingO
 * @date 2025-03-20 17:27:18
 * @version 1.0.0
 */
@EnableWebFlux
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
