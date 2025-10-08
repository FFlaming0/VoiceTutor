package tech.fflamingo.userserver.exception;

import lombok.Getter;
import lombok.Setter;
import tech.fflamingo.common.enums.BaseResultInfo;
import tech.fflamingo.common.enums.StatusEnum;

/**
 * @author FFlamingO
 * 自定义异常类
 */
@Getter
@Setter
public class BaseException extends RuntimeException {

    /**
     * 响应码
     */
    protected Integer code;
    /**
     * 响应信息
     */
    protected String msg;

    public BaseException() {
        super();
    }

    public BaseException(BaseResultInfo baseErrorInfo) {
        super(String.valueOf(baseErrorInfo.getCode()));
        this.code = baseErrorInfo.getCode();
        this.msg = baseErrorInfo.getMsg();
    }

    public BaseException(BaseResultInfo baseErrorInfo, Throwable cause) {
        super(String.valueOf(baseErrorInfo.getCode()), cause);
        this.code = baseErrorInfo.getCode();
        this.msg = baseErrorInfo.getMsg();
    }

    public BaseException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public BaseException(Integer code, String msg) {
        super(String.valueOf(code));
        this.code = code;
        this.msg = msg;
    }

    public BaseException(Integer code, String msg, Throwable cause) {
        super(String.valueOf(code), cause);
        this.code = code;
        this.msg = msg;
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
