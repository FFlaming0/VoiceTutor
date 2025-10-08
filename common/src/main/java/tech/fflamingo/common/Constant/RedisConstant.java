package tech.fflamingo.common.Constant;


/**
 *
 * @description Redis常量
 * @author FFlamingO
 * @date 2025-02-08 16:55:27
 * @version 1.0.0
 */
public class RedisConstant {
    /**
     * 登录验证码key前缀 prefix+account
     */
    public static final String LOGIN_AUTH_KEY = "login:auth:";
    /**
     * 重置密码验证码key前缀 prefix+account
     */
    public static final String RESET_AUTH_KEY = "reset:auth:";
    /**
     * 注册账号验证码key前缀 prefix+account
     */
    public static final String REGISTER_AUTH_KEY = "register:auth:";
    /**
     * 验证码生存时间 单位Minute
     */
    public static final Long AUTH_TTL = 5L;
    /**
     * 登录验证信息key前缀 prefix+token
     */
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final String HISTORY_USER_KEY = "history:token:";
    /**
     * 管理员信息前缀
     */
    public static final String ADMIN_INFO_KEY = "admin:info";
    public static final String ACC_INFO_KRY = "account:info";

}
