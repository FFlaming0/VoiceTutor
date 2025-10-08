package tech.fflamingo.common.enums;

/**
 *
 * @description 返回信息接口
 * @author FFlamingO
 * @date 2025-01-16 10:52:30
 * @version 1.0.0
 */
public interface BaseResultInfo {

    /**
     * 获取状态码
     * @return 状态码
     */
    Integer getCode();
    
    /**
     * 获取状态信息
     * @return 状态信息信息
     */
    String getMsg();
}
