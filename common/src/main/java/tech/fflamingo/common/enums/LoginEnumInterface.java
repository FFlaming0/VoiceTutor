package tech.fflamingo.common.enums;

/**
 *
 * @description 登录枚举信息接口
 * @author FFlamingO
 * @date 2025-02-08 16:44:25
 * @version 1.0.0
 */
public interface LoginEnumInterface {
    /**
     * 获取状态码
     * @return 状态码
     */
    Boolean getStatus();

    /**
     * 获取状态信息
     * @return 状态信息信息
     */
    String getMsg();
}
