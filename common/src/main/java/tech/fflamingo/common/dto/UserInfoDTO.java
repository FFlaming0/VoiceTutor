package tech.fflamingo.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.fflamingo.common.entity.User;

/**
 *
 * @description 用户信息
 * @author FFlamingO
 * @date 2025-01-16 12:06:57
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDTO {
    private String userId;
    private String username;
    private String telephone;
    private String email;
    private String avatar;
    private String address;

    /**
     * 构造器-转换  User ⇒ UserInfoDTO
     * @param user User 实体类
     */
    public UserInfoDTO(User user) {
        this.userId = user.getUserId();
        this.username = user.getUsername();
        this.telephone = user.getTelephone();
        this.email = user.getEmail();
        this.avatar = user.getAvatar();
        this.address = user.getAddress();
    }
}
