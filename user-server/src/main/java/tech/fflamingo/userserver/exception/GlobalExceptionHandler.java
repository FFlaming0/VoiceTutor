package tech.fflamingo.userserver.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import tech.fflamingo.common.enums.StatusEnum;

import java.io.IOException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("非法参数: " + e.getMessage());
    }

    // 处理SQL唯一约束异常
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleSQLIntegrityConstraintViolationException(SQLIntegrityConstraintViolationException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", "数据冲突");
        response.put("message", "数据库中已有重复的条目: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    // 处理请求参数验证失败异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", "请求参数不合法");
        response.put("message", ex.getBindingResult().getFieldError().getDefaultMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // 处理缺少请求参数的异常
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", "缺少请求参数");
        response.put("message", "请求缺少必要的参数: " + ex.getParameterName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * 处理自定义异常类
     * @param e 自定义异常类对象
     * @return 同意异常响应结果
     */
    @ExceptionHandler(value = BaseException.class)
    @ResponseBody
    public ResponseEntity<?> BaseExceptionHandler(BaseException e) {
        log.error("发生异常, exception: {}", e.getMsg());
        return ResponseEntity.internalServerError().body(Map.of("error", e.getCode(), "message", e.getMessage()));
    }

    /**
     * 处理空指针异常
     * @param e 空指针异常类对象
     * @return 统一异常响应结果
     */
    @ExceptionHandler(value = NullPointerException.class)
    @ResponseBody
    public ResponseEntity<?> nullPointExceptionHandler(NullPointerException e) {
        log.error("NullPointException: {}", e.getCause().toString().split("\n")[0]);
        return ResponseEntity.internalServerError().body("数据异常");
    }

    /**
     * 处理其他异常
     * @param e 其他异常类对象
     * @return 统一异常响应结果
     */
    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public ResponseEntity<?> exceptionHandler(Exception e) {
//        log.error("Unknown Error: {}", e.getCause().toString().split("\n")[0]);
        e.printStackTrace();
        return ResponseEntity.internalServerError().build();
    }

    /**
     * 处理IO异常
     * @return 统一响应结果
     */
    @ExceptionHandler(value = IOException.class)
    @ResponseBody
    public ResponseEntity<?> IOHandler() {
        log.error(StatusEnum.IOEXCEPTION.getMsg());
        return ResponseEntity.internalServerError().body(StatusEnum.IOEXCEPTION);
    }

}
