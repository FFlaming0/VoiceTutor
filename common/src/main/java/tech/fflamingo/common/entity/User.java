package tech.fflamingo.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.fflamingo.common.dto.UserInfoDTO;

import java.time.LocalDateTime;

/**
 *
 * @description 用户实体类
 * @author FFlamingO
 * @date 2025-01-16 10:48:27
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    public static final String DEFAULT_AVATAR = "https://fuchuang-fflamingo.oss-cn-hangzhou.aliyuncs.com/avatar/default_avatar.png";
    public static final String DEFAULT_PASSWORD = "voice_tutor";
    public static final String DEFAULT_USERNAME_PREFIX = "用户-";
    private static final int STATE_ADMIN = 0;
    private static final int STATE_DEFAULT = 100;

    private String userId;
    private String username;
    private String telephone;
    private String email;
    private String password;
    private String avatar = DEFAULT_AVATAR;
    private String address;
    private Integer state = STATE_DEFAULT;
    private LocalDateTime createTime;
    private LocalDateTime lastLogin;

    public User(UserInfoDTO userInfoDTO) {
        this.userId = userInfoDTO.getUserId();
        this.username = userInfoDTO.getUsername();
        this.telephone = userInfoDTO.getTelephone();
        this.email = userInfoDTO.getEmail();
        this.password = DEFAULT_PASSWORD;
        this.avatar = DEFAULT_AVATAR;
        this.address = userInfoDTO.getAddress();
        this.state = STATE_DEFAULT;
        this.createTime = LocalDateTime.now();
        this.lastLogin = LocalDateTime.now();
    }
}
