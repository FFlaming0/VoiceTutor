package tech.fflamingo.common.utils;

/**
 *
 * @description 正则判断格式
 * @author FFlamingO
 * @date 2025-02-08 20:32:13
 * @version 1.0.0
 */
public abstract class RegexPatterns {
    /**
     * 手机号正则
     */
    public static final String PHONE_REGEX = "^1([38][0-9]|4[579]|5[0-3,5-9]|6[6]|7[0135678]|9[89])\\d{8}$";
    /**
     * 邮箱正则
     * \d{4} 入学年份
     * 09 软件工程
     * (09|12|16) 大类、互加、工软
     * \d{2} 班级
     * 0\d{2} 尾号
     * @std.uestc.edu.cn 学生邮箱
     */
    public static final String EMAIL_UESTC_REGEX = "^\\d{4}09(09|12|16)\\d{2}0\\d{2}@std.uestc.edu.cn$";
    public static final String EMAIL_REGEX = "^[\\w.-]{3,18}@[\\w.-]+\\.[a-zA-Z]{2,}$";
//    public static final String EMAIL_REGEX = "^(\\w+([-.][A-Za-z0-9]+)*){3,18}@\\w+([-.][A-Za-z0-9]+)*\\.\\w+([-.][A-Za-z0-9]+)*$";

    public static final String USERNAME_REGEX = "^.{0,30}$";
    /**
     * 管理员账号正则
     */
    public static final String ADMIN_ACC_REGEX = "^(front_end|back_end|machine_learning)_uestc_zeqistudio@163.com$";
    /**
     * 密码正则。4~32位的字母、数字、下划线
     */
    public static final String PASSWORD_REGEX = "^\\w{4,32}$";
    /**
     * 验证码正则, 6位数字
     */
    public static final String VERIFY_CODE_REGEX = "^\\d{6}$";
    /**
     * 头像文件名正则
     */
    public static final String PICTURE_NAME_REGEX = "^(.jpg|.png|.jpeg)$";

    /**
     * 某种语言正则
     */
    public static final String LANGUAGE_REGEX = "^.{9}[文语]$";
}
