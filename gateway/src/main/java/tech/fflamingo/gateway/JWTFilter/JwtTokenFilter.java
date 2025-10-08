package tech.fflamingo.gateway.JWTFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Data
@Slf4j
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtTokenFilter implements GlobalFilter, Ordered {
    private String signKey;
    private String secretKey;
    private List<String> excludePaths = new ArrayList<>();


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        // 检查路径是否需要排除
        String path = request.getPath().value();
        PathMatcher pathMatcher = new AntPathMatcher();
        for (String excludePath : excludePaths) {
            if (pathMatcher.match(excludePath, path)) {
                log.debug("排除路径，直接放行");
                return chain.filter(exchange); // 直接放行
            }
        }

        // 检查 token 头是否存在且格式正确
        String authorization = request.getHeaders().getFirst("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try {
            String token = decrypt(authorization.substring(7));
            log.debug("未排除, token: {}", token);
            // 解析JWT
            Claims body = Jwts.parser()
                    .setSigningKey(signKey)
                    .parseClaimsJws(token)
                    .getBody();

            String userId = body.get("userId", String.class); // 假设JWT中包含userId字段

            // 添加userId到请求头
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Id", userId)
                    .header("token", token)
                    .build();

            // 传递修改后的请求
            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (JwtException e) {
            // Token无效或过期
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        } catch (InvalidKeyException e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";

    private static final int IV_LENGTH = 16; // IV长度(字节)
    private static final String AES_ALGORITHM = "AES/CBC/PKCS5Padding";

    /**
     *
     * @description 解密JWT令牌
     * @author FFlamingO
     * @date 2025-04-02 15:33:24
     * @param encryptedText 加密字符串
     * @return 解密后的JWT令牌
     * @throws Exception
     */
    public static String decrypt(String encryptedText) throws Exception {
        int strLen = encryptedText.length();
        String aesKeyBase64 = encryptedText.substring(strLen - 44);
        String jwtEncrypter = encryptedText.substring(0, strLen - 44);

        byte[] combined = Base64.getDecoder().decode(jwtEncrypter);
        byte[] aesKey = Base64.getDecoder().decode(aesKeyBase64);

        // 提取IV和密文
        byte[] iv = new byte[IV_LENGTH];
        byte[] encrypted = new byte[combined.length - IV_LENGTH];
        System.arraycopy(combined, 0, iv, 0, IV_LENGTH);
        System.arraycopy(combined, IV_LENGTH, encrypted, 0, encrypted.length);

        Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

        byte[] decrypted = cipher.doFinal(encrypted);
        return new String(decrypted);
    }
}
