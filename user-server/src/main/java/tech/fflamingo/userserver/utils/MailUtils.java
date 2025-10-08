package tech.fflamingo.userserver.utils;

import jakarta.annotation.Resource;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

import static tech.fflamingo.userserver.constant.RedisConstant.*;

/**
 * @author FFalmingO
 * 邮箱工具类
 */
@Component
public class MailUtils {

    // 常数
    public static String MAIL_ADDR;
    public static final String MAIL_SENDER_NAME = "VocalMind";
    public static final String TITLE = "Welcome to VocalMind.";
    public static final String MAIL_HTML = "authMailTemplate.html";
    @Value("${spring.mail.username}")
    public void setMailAddr(String mailAddr) {
        MAIL_ADDR = mailAddr;
    }

    // 时间戳位数
    private static final int TIME_STAMP_FIGURE = 13;
    private static final int STAMP_SUFFIX = 3;

    @Resource
    private TemplateEngine engine;


    /**
     * 生成指定位数的随机数字符串
     * @param length 指定长度
     * @return 生成的字符串
     */
    public String authGenerator(int length) {
        String suffix = Long.toString(System.currentTimeMillis()).substring(TIME_STAMP_FIGURE - STAMP_SUFFIX - 1, TIME_STAMP_FIGURE - 1);
        String prefix = String.valueOf(((Math.random() * 9 + 1) * 1000000)).substring(0, length - STAMP_SUFFIX);
        return prefix + suffix;
    }

    /**
     * 配置MimeMessageHelper
     * @param mimeMessage
     * @param email 用户邮箱
     * @param auth 验证码
     * @param prefix 服务类型
     * @throws Exception 异常
     */
    public void mailSetter(MimeMessage mimeMessage, String email, String auth, String prefix) throws Exception {
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false);
        // 设置邮件参数
        helper.setFrom(MAIL_ADDR, MAIL_SENDER_NAME);
        helper.setTo(email);
        helper.setSubject(TITLE);

        // 填充邮件内容
        Map<String, Object> mailMap = new HashMap<>();
        mailMap.put("auth", auth);
        String context = switch (prefix) {
            case LOGIN_AUTH_KEY -> {
                mailMap.put("operation", "登录");
                yield mailContext(mailMap);
            }
            case RESET_AUTH_KEY -> {
                mailMap.put("operation", "找回密码");
                yield mailContext(mailMap);
            }
            case REGISTER_AUTH_KEY -> {
                mailMap.put("operation", "注册");
                yield mailContext(mailMap);
            }
            default -> "";
        };
        helper.setText(context, true);
    }

    /**
     * 获取templates中的模板html并填充数据
     * @param map 数据Map
     * @return html形式字符串
     */
    private String mailContext(Map<String, Object> map) {
        Context context = new Context();
        context.setVariables(map);
        return engine.process(MAIL_HTML, context);
    }
}
