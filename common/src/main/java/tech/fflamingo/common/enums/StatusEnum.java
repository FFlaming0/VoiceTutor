package tech.fflamingo.common.enums;

/**
 *
 * @description 自定义返回结果枚举
 * TODO 自定义返回结果枚举待修改 - 适配ResponseEntity
 * @author FFlamingO
 * @date 2025-01-16 10:52:45
 * @version 1.0.0
 */
public enum StatusEnum implements BaseResultInfo {

    //异常定义
    /**
     * 成功响应
     */
    SUCCESS(200, "success"),
    /**
     * 未登录
     */
    NOT_LOGIN(401, "not login"),
    /**
     * 文件格式错误
     */
    FORMAT_ERROR(415, "文件格式错误"),
    FILE_NOT_UPLOAD(400, "请选择文件上传"),
    FILE_TOO_LARGE(415, "文件过大"),
    /**
     * ID不存在
     */
    ID_NOT_FOUND(416, "ID不存在"),
    /**
     * 服务器繁忙
     */
    BUSY(500, "服务器错误，请重试)"),
    /**
     * 数据异常(空指针)
     */
    DATA_ERROR(500, "DATA_ERROR"),
    /**
     * 响应超时
     */
    TIME_OUT(500, "time out"),
    /**
     * IO异常
     */
    IOEXCEPTION(500, "IOStream Exception"),
    /**
     * 权限不足
     */
    INSUFFICIENT_AUTHORITY(403, "permission denied"),
    /**
     * 注销失败
     */
    DELETE_ERROR(500, "delete error"),

    REQUEST_ERROR(404, "请求错误"),

    ACCOUNT_NOT_FOUND(400, "account not found"),
    ACCOUNT_INVALID(400, "account is invalid");


    /**
     * 响应码
     */
    private final Integer code;
    /**
     * 响应信息
     */
    private final String msg;

    /**
     * 构造器
     * @param code 响应码
     * @param msg 响应信息
     */
    StatusEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }
}
