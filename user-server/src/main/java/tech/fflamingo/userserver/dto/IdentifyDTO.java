package tech.fflamingo.userserver.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @description 身份认证实体类
 * @author FFlamingO
 * @date 2025-01-17 13:33:14
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdentifyDTO {

    private String account;
    private String email;
    private String telephone;
    private String username;
    private String password;
    private String authCode;
    @JsonProperty(value = "isAuth")
    private Boolean isAuth;
}
