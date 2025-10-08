package tech.fflamingo.userserver.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

/**
 *
 * @description JWT工具类
 * @author FFlamingO
 * @date 2025-02-08 17:23:10
 * @version 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JWTUtils {
    private String signKey;
    private Long expire; //过期时间
    private String secretKey;


    /**
     *
     * @description 生成JWT令牌
     * @author FFlamingO
     * @date 2025-02-08 17:23:26
     * @param claims JWT第二部分负载 payload 中存储的内容
     * @return jwt令牌字符串
     */
    public String generateJwt(Map<String, Object> claims){
        try {
            return encrypt(generateAesKey(), Jwts.builder()
                    .addClaims(claims)
                    .signWith(SignatureAlgorithm.HS256, signKey)
                    .setExpiration(new Date(System.currentTimeMillis() + expire))
                    .compact());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // AES加密算法参数
    private static final String AES_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final int IV_LENGTH = 16; // IV长度(字节)

    /**
     *
     * @description 生成AES密钥
     * @author FFlamingO
     * @date 2025-04-02 15:35:37
     * @return AES密钥
     */
    // 生成AES密钥（256位）
    public static byte[] generateAesKey() {
        byte[] key = new byte[32]; // AES-256
        new SecureRandom().nextBytes(key);
        return key;
    }

    /**
     *
     * @description AES加密
     * @author FFlamingO
     * @date 2025-04-02 15:31:56
     * @param aesKey AES加密密钥
     * @param data 加密数据
     * @return 加密结果字符串
     * @throws Exception
     */
    public static String encrypt(byte[] aesKey, String data) throws Exception {
        Cipher cipher = Cipher.getInstance(AES_ALGORITHM);

        // 生成随机IV
        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

        byte[] encrypted = cipher.doFinal(data.getBytes());

        byte[] combined = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

        return Base64.getEncoder().encodeToString(combined) + Base64.getEncoder().encodeToString(aesKey);
    }

    /**
     *
     * @description 解析JWT令牌
     * @author FFlamingO
     * @date 2025-02-08 17:23:47
     * @param jwt JWT令牌
     * @return JWT第二部分负载 payload 中存储的内容
     */
    public String parseJWT(String jwt){
        Claims body = Jwts.parser()
                .setSigningKey(signKey)
                .parseClaimsJws(jwt)
                .getBody();
        return body.get("userId", String.class);
    }
}
