package tech.fflamingo.historyserver.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import tech.fflamingo.common.dto.HistoryDTO;
import tech.fflamingo.common.entity.History;
import tech.fflamingo.historyserver.body.TextAudio;

import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @description 历史记录 - DAO层
 * @author FFlamingO
 * @date 2025-02-13 21:07:26
 * @version 1.0.0
 */
@Mapper
public interface HistoryDaoMapper {

    @Select("select history_id, user_id, sample_id, origin_name, origin, after, state, type, create_time " +
            "from fuchuang.history " +
            "where user_id = #{userId} and state <> -1 " +
            "ORDER BY create_time desc " +
            "limit #{start}, 30 ")
    List<History> selectHistoryByUserId(String userId, Integer start);
    @Select("select count(*) from fuchuang.history " +
            "where user_id = #{userId} and state <> -1 ")
    Integer getHistoryNum(String userId);

    @Select("select history_id, user_id, sample_id, origin_name, origin, after, state, type, create_time " +
            "from fuchuang.history " +
            "where user_id = #{userId} and type = #{historyType} and state <> -1 " +
            "ORDER BY create_time desc " +
            "limit #{start}, 30")
    List<History> selectHistoryByUserIdAndType(String userId, Integer historyType, Integer start);
    @Select("select count(*) from fuchuang.history " +
            "where user_id = #{userId} and type = #{historyType} and state <> -1 ")
    Integer getHistoryNumWithType(String userId, Integer historyType);

    @Select("select history_id, user_id, sample_id, origin_name, origin, after, state, type, create_time " +
            "from fuchuang.history " +
            "where user_id = #{userId} and history_id = #{historyId} and type = #{historyType}")
    History selectHistoryByHistoryId(String userId, Integer historyId, Integer historyType);

    @Insert("insert into fuchuang.history " +
            "(user_id, sample_id, sample_url, sample_txt, origin_name, origin, after, state, type, create_time) values " +
            "(#{userId}, #{historyDTO.sampleId}, #{historyDTO.sampleUrl}, #{historyDTO.sampleTxt}, #{historyDTO.originName}, #{historyDTO.origin}, " +
            "#{historyDTO.after}, 0, #{historyDTO.type}, #{time})")
    void newHistory(HistoryDTO historyDTO, String userId, LocalDateTime time);

    void newHistory_(History history);

    @Insert("insert into fuchuang.text_audio (history_id, content, speed, tone) " +
            "values (#{historyId}, #{text}, #{speed}, #{tone})")
    void newTextAudioHistory(Integer historyId, String text, String speed, String tone);

    @Update("update fuchuang.history set state = -1 where user_id = #{userId} and state <> -1")
    Integer deleteHistory(String userId);

    Integer deleteHistoryById(List<Integer> ids, String userId);

    @Select("select * from fuchuang.history " +
            "where user_id = #{userId} and state = 0 and type = #{type} " +
            "limit #{start}, 50")
    List<History> getTextAudioHistoryByUserId(String userId, Integer start, Integer type);

    @Select("select * from fuchuang.text_audio where history_id = #{historyId}")
    TextAudio getTextAudiobyHistoryId(Integer historyId);
}
