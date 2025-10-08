package tech.fflamingo.gateway.config;

import org.springframework.boot.web.embedded.netty.NettyReactiveWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import reactor.netty.http.HttpProtocol;

/**
 *
 * @description Web配置
 * @author FFlamingO
 * @date 2025-03-21 19:28:45
 * @version 1.0.0
 */
@Component
public class WebConfig {

    /**
     *
     * @description 配置服务器支持HTTP1.0
     * @author FFlamingO
     * @date 2025-03-21 19:28:52
     * @return
     */
    @Bean
    public WebServerFactoryCustomizer<NettyReactiveWebServerFactory> httpVersionCustomizer() {
        return factory -> factory.addServerCustomizers(httpServer ->
                httpServer.protocol(HttpProtocol.HTTP11));
    }
}
