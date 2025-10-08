package tech.fflamingo.userserver.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.userserver.dto.IdentifyDTO;

import java.util.Map;

/**
 *
 * @description UserService
 * @author FFlamingO
 * @date 2025-02-08 17:19:04
 * @version 1.0.0
 */
public interface UserService {
    UserInfoDTO getUserInfo() throws JsonProcessingException;

    UserInfoDTO uploadUserInfo(UserInfoDTO userInfoDTO) throws JsonProcessingException;

    Map<Boolean, String> login(IdentifyDTO identifyDTO) throws JsonProcessingException;

    Map<Boolean, String> register(IdentifyDTO identifyDTO) throws JsonProcessingException;

    boolean sendAuth(String account, Integer type, int accType) throws Exception;

    Map<Boolean, String> resetPass(IdentifyDTO identifyDTO);
}
