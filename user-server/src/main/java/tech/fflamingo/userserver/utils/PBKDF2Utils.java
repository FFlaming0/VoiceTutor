package tech.fflamingo.userserver.utils;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.math.BigInteger;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;

/**
 *
 * @description 密码加密工具类
 * <a href="https://blog.csdn.net/huoji555/article/details/83659687">PBKDF2算法java实现</a>
 * @author Ragty
 */
public class PBKDF2Utils {

    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA1";

    private static final int SALT_BYTE_SIZE = 32 / 2;
    private static final int HASH_BIT_SIZE = 128 * 4;
    private static final int PBKDF2_ITERATION = 1000;


    /**
     * 验证输入的密码
     * @param rawPassword 输入的密码
     * @param encryptedPassword 加密后的密码
     * @param salt 盐值
     * @return true 密码正确   false 密码错误
     */
    public static boolean authenticate(String rawPassword, String encryptedPassword, String salt) {
        String encryptedRawPassword = getEncryptedPassword(rawPassword, salt);

        return encryptedRawPassword.equals(encryptedPassword);
    }

    /**
     * 生成加密密文
     * @param password 原密码
     * @param salt 盐值
     * @return 加密密文
     */
    public static String getEncryptedPassword(String password, String salt) {
        KeySpec keySpec = new PBEKeySpec(password.toCharArray(), fromHex(salt), PBKDF2_ITERATION, HASH_BIT_SIZE);
        SecretKeyFactory secretKeyFactory;
        try {
            secretKeyFactory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
            return toHex(secretKeyFactory.generateSecret(keySpec).getEncoded());
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 生成盐值
     * @return 盐值
     */
    public static String generateSalt() {
        SecureRandom random;
        try {
            random = SecureRandom.getInstance("SHA1PRNG");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        byte[] salt = new byte[SALT_BYTE_SIZE];
        random.nextBytes(salt);

        return toHex(salt);
    }

    /**
     * 十六进制转二进制字符串
     * @param hex 原十六进制字符串
     * @return 转换后字节数组
     */
    private static byte[] fromHex(String hex) {
        byte[] binary = new byte[hex.length() / 2];
        for (int i = 0; i < binary.length; i++) {
            binary[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return binary;
    }

    /**
     * 二进制数组转十六进制字符串
     * @param array 原二进制数组
     * @return 转换后十六进制字符串
     */
    private static String toHex(byte[] array) {
        BigInteger bi = new BigInteger(1, array);
        String hex = bi.toString(16);
        int paddingLength = (array.length * 2) - hex.length();
        if (paddingLength > 0) {
            return String.format("%0" + paddingLength + "d", 0) + hex;
        } else {
            return hex;
        }
    }
}
