package tech.fflamingo.userserver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 *
 * @description 配置Redis序列化器
 * @author FFlamingO
 * @date 2025-04-02 16:15:51
 * @version 1.0.0
 */
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // 1. 设置键（Key）的序列化器为StringRedisSerializer [[2]][[4]][[7]]
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer()); // 哈希键同样处理

        // 2. 设置值（Value）的序列化器（可选，示例使用JSON）
        template.setValueSerializer(new Jackson2JsonRedisSerializer<>(Object.class));
        template.setHashValueSerializer(new Jackson2JsonRedisSerializer<>(Object.class));

        // 3. 禁用默认序列化器（可选，避免冲突）[[8]][[10]]
        template.setDefaultSerializer(null);
        template.setEnableDefaultSerializer(false);

        return template;
    }
}
