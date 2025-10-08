package tech.fflamingo.common.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import tech.fflamingo.common.enums.BaseResultInfo;

import static tech.fflamingo.common.enums.StatusEnum.SUCCESS;


/**
 *
 * @description 自定义统一响应结果传输类
 * 大部分响应信息见tech.fflamingo.enums.StatusEnum
 * @author FFlamingO
 * @date 2025-01-16 10:47:42
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
public class ResultResponse {

    private Integer code;
    private String msg;
    private Object data;

    public ResultResponse(Integer code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 自定义构造器
     * @param code 响应码
     * @param msg 响应信息
     */
    public ResultResponse(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 无返回值  成功响应
     * @return null
     */
    public static ResultResponse success() {
        return new ResultResponse(SUCCESS.getCode(), SUCCESS.getMsg(), null);
    }

    /**
     * 有返回值 成功相应
     * @param data 需要传回前端的数据
     * @return 统一响应实体类-附带所需数据
     */
    public static ResultResponse success(Object data) {
        return new ResultResponse(SUCCESS.getCode(), SUCCESS.getMsg(), data);
    }


    /**
     * 失败响应 传入预定义的失败类型
     * @param errorInfo tech.zeqi.enums.StatusEnum
     * @return 统一响应结果
     */
    public static ResultResponse error(BaseResultInfo errorInfo) {
        return new ResultResponse(
                errorInfo.getCode(),
                errorInfo.getMsg()
        );
    }

    /**
     * 失败响应 传入自定义响应码及响应信息
     * @param code 响应码
     * @param msg 响应信息
     * @return 统一响应结果
     */
    public static ResultResponse error(Integer code, String msg) {
        return new ResultResponse(code, msg);
    }

    /**
     * 失败响应 传入响应信息
     * @param msg 响应信息
     * @return 统一响应结果
     */
    public static ResultResponse error(String msg) {
        return new ResultResponse(0, msg);
    }

    /**
     * 失败响应 传入响应信息
     * @param msg 响应信息
     * @return 统一响应结果
     */
    public static ResultResponse errorLogin(String msg) {
        return new ResultResponse(401, msg);
    }

}
