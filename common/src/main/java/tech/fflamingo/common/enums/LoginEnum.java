package tech.fflamingo.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @description 登录枚举
 * TODO 枚举信息待完善
 * @author FFlamingO
 * @date 2025-02-08 16:43:58
 * @version 1.0.0
 */
public enum LoginEnum implements LoginEnumInterface {

    // 枚举定义
    /**
     * 服务器繁忙
     */
    BUSY(false, "Server Busy"),
    /**
     * 邮箱不合法
     */
    ACC_INVALID(false, "账号格式不正确"),
    /**
     * 验证码错误
     */
    AUTH_ERROR(false, "验证码错误"),
    /**
     * 账号重复
     */
    ACC_DUPLICATED(false, "账号已注册"),
    /**
     * 账号未注册
     */
    ACC_NOT_FOUND(false, "账号未注册"),
    /**
     * 密码错误
     */
    PASSWORD_ERROR(false, "密码错误"),
    /**
     * 密码格式不合法
     */
    PASSWORD_INVALID(false, "密码格式不正确，请输入4-32位的字符串"),
    /**
     * 修改密码时密码不能为空
     */
    PASSWORD_NULL(false, "密码不能为空")
    ;

    /**
     * 成功登录指示
     */
    private final Boolean status;
    /**
     * 登录信息
     */
    private final String msg;


    /**
     * 构造器
     * @param status 指示
     * @param msg 信息
     */
    LoginEnum(Boolean status, String msg) {
        this.status = status;
        this.msg = msg;
    }

    @Override
    public Boolean getStatus() {
        return status;
    }

    @Override
    public String getMsg() {
        return msg;
    }

    /**
     * 将登录信息转成Map<Boolean, String>
     * @return Map<Boolean, String>
     */
    public Map<Boolean, String> loginEnum2Map() {
        System.out.println(this.msg);
        return new HashMap<>(Map.of(this.getStatus(), this.getMsg()));
    }
}
