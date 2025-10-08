package tech.fflamingo.common.utils;

import io.micrometer.common.util.StringUtils;

/**
 *
 * @description 正则判断工具类
 * @author FFlamingO
 * @date 2025-02-08 20:32:43
 * @version 1.0.0
 */
public class RegexUtils {

    /**
     *
     * @description 是否是有效手机格式
     * @author FFlamingO
     * @date 2025-02-08 20:32:55
     * @param phone 要校验的手机号
     * @return true:有效，false:无效
     */
    public static boolean isPhoneValid(String phone){
        return isMatch(phone, RegexPatterns.PHONE_REGEX);
    }

    /**
     *
     * @description 是否是有效邮箱格式
     * @author FFlamingO
     * @date 2025-02-08 20:33:24
     * @param email 要校验的邮箱
     * @return true:有效，false:无效
     */
    public static boolean isEmailValid(String email){
        return isMatch(email, RegexPatterns.EMAIL_REGEX);
    }

    /**
     *
     * @description 是否是有效管理员账号格式
     * @author FFlamingO
     * @date 2025-02-08 20:33:24
     * @param account 要校验的账号
     * @return true:有效，false:无效
     */
    public static boolean isAdminAccValid(String account){
        return isMatch(account, RegexPatterns.ADMIN_ACC_REGEX);
    }

    /**
     *
     * @description 是否是有效邮箱格式
     * @author FFlamingO
     * @date 2025-02-08 20:33:24
     * @param auth 要校验的邮箱
     * @return true:有效，false:无效
     */
    public static boolean isAuthValid(String auth){
        return isMatch(auth, RegexPatterns.VERIFY_CODE_REGEX);
    }

    /**
     *
     * @description 是否是有效邮箱格式
     * @author FFlamingO
     * @date 2025-02-08 20:33:24
     * @param password 要校验的邮箱
     * @return true:有效，false:无效
     */
    public static boolean isPasswordValid(String password) {
        return isMatch(password, RegexPatterns.PASSWORD_REGEX);
    }

    /**
     *
     * @description 是否是有效邮箱格式
     * @author FFlamingO
     * @date 2025-02-08 20:33:24
     * @param imageName 要校验的邮箱
     * @return true:有效，false:无效
     */
    public static boolean isPictureValid(String imageName) {
        return isMatch(imageName, RegexPatterns.PICTURE_NAME_REGEX);
    }

    public static boolean isUsernameValid(String username) {
        return isMatch(username, RegexPatterns.USERNAME_REGEX);
    }

    public static boolean isLanguageTagValid(String tag) {
        return isMatch(tag, RegexPatterns.LANGUAGE_REGEX);
    }

    /**
     *
     * @description 校验是否符合正则格式
     * @author FFlamingO
     * @date 2025-02-08 20:34:49
     * @param str 校验字符串
     * @param regex 正则规则
     * @return true:有效，false:无效
     */
    private static boolean isMatch(String str, String regex){
        if (StringUtils.isBlank(str)) {
            return false;
        }
        return str.matches(regex);
    }

}
