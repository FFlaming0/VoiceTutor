package tech.fflamingo.daoserver.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import tech.fflamingo.common.dto.UserInfoDTO;
import tech.fflamingo.common.entity.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @description UserDAO
 * @author FFlamingO
 * @date 2025-01-16 19:10:14
 * @version 1.0.0
 */
@Mapper
public interface UserDaoMapper {

    @Select("select * from fuchuang.user where user_id = #{userId}")
    User selectUserByUserId(Integer userId);

    User selectUserInfoAndCipher(String account);

    @Select("select username, telephone, email from fuchuang.user")
    List<User> selectAccounts();

    @Select("select user_id from fuchuang.user where email = #{email}")
    String selectUserId(String email);

    void insertUser(User user);

    void updateUser(UserInfoDTO userInfoDTO);

    @Update("update fuchuang.user set last_login = #{now} where user_id = #{userId}")
    void updateLoginTimeByUserId(String userId, LocalDateTime now);

    void updatePassword(String email, String password);
}
