package tech.fflamingo.audioserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.config.ViewResolverRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import reactor.core.publisher.Mono;


//@EnableWebFlux
//@Configuration
//public class WebConfig implements WebFluxConfigurer {
//    @Override
//    public void configureViewResolvers(ViewResolverRegistry registry) {
//        registry.viewResolver((viewName, locale) -> {
//            return Mono.empty(); // 直接返回空，避免视图解析
//        });
//    }
//}
//@Configuration
//public class WebConfig implements WebFluxConfigurer {
//    @Override
//    public void configureHttpMessageCodecs(ServerCodecConfigurer configurer) {
//        ObjectMapper mapper = new ObjectMapper()
//                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS); // 关键配置
//        configurer.defaultCodecs().jackson2JsonEncoder(new Jackson2JsonEncoder(mapper));
//        WebFluxConfigurer.super.configureHttpMessageCodecs(configurer);
//    }
//}