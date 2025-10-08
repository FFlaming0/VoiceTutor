package tech.fflamingo.audioserver.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.function.client.WebClient;

/**
 *
 * @description 配置ml请求WebClient
 * @author FFlamingO
 * @date 2025-03-19 15:23:05
 * @version 1.0.0
 */
@Data
@EnableWebFlux
@Configuration
@ConfigurationProperties(prefix = "ml")
public class WebClientConfig {

    private String serverUrl;

    @Bean
    public WebClient mlWebClient() {
        return WebClient.builder()
                .baseUrl(serverUrl)
                .build();
    }

    @Bean
    @LoadBalanced
    public WebClient fileManageWebClient() {
        return WebClient.builder()
                .build();
    }
}
