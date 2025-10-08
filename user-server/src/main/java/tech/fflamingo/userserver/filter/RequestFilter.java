package tech.fflamingo.userserver.filter;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RequestFilter {
    @Bean
    public RequestInterceptor requestSizeInterceptor() {
        return template -> {
            if (template.body() != null) {
                int byteSize = template.body().length;
                String feignClientName = "Unknown";
                if (template.feignTarget() != null) {
                    feignClientName = template.feignTarget().type().getSimpleName();
                }
                System.out.println("FeignClient: " + feignClientName
                        + ", size: " + byteSize + " bytes");
            }
        };
    }
}
