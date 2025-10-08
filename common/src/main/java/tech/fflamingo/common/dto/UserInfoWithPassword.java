package tech.fflamingo.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @description DTO - 同时传递用户信息和用户密码
 * @author FFlamingO
 * @date 2025-03-14 16:41:04
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoWithPassword {

    private UserInfoDTO userInfoDTO;
    private String password;

}
