package tech.fflamingo.userserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.fflamingo.common.dto.UserInfoDTO;

/**
 *
 * @description Redis信息
 * @author FFlamingO
 * @date 2025-01-16 11:12:14
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RedisUserInfo {
    private UserInfoDTO userInfoDTO;
    private String jwt;
}
