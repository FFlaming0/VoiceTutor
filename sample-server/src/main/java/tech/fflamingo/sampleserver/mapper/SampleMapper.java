package tech.fflamingo.sampleserver.mapper;

import org.apache.ibatis.annotations.*;
import tech.fflamingo.common.entity.Sample;

import java.util.List;

/**
 *
 * @description 样本 DAO
 * @author FFlamingO
 * @date 2025-02-28 21:34:44
 * @version 1.0.0
 */
@Mapper
public interface SampleMapper {

    @Select("select sample_id, sample_name, remark, language, dialect, tone, gender, origin_audio, txt " +
            "from fuchuang.sample " +
            "where user_id = #{userId} " +
            "order by time ")
    List<Sample> getSampleList(String userId);

    @Select("select sample_id, sample_name, remark, language, dialect, tone, gender, origin_audio, txt " +
            "from fuchuang.sample " +
            "where user_id = '00000000000000000000000000000000'")
    List<Sample> getStandardSampleList();

    List<Sample> getSampleWithTags(String userId, List<String> language, List<String> tags);

    @Select("select origin_audio from fuchuang.sample " +
            "where user_id = #{userId} and sample_id = #{sampleId}")
    String getDeleteURLList(String sampleId, String userId);


    @Insert("insert into fuchuang.sample " +
            "(sample_id, user_id, sample_name, remark, language, dialect, tone, gender, origin_audio, txt, time) " +
            "values (#{sampleId}, #{userId}, #{sampleName}, #{remark}, #{language}, #{dialect}, #{tone}, #{gender}, #{originAudio}, #{txt}, #{time})")
    void insert(Sample newSample);


    @Update("update fuchuang.sample " +
            "set sample_name = #{sampleName}, " +
            "remark = #{remark}, " +
            "language = #{language}, " +
            "dialect = #{dialect}, " +
            "tone = #{tone}, " +
            "gender = #{gender}, " +
            "origin_audio = #{originAudio}, " +
            "txt = #{txt} " +
            "where user_id = #{userId} and sample_id = #{sampleId}")
    void update(Sample sample);


    @Delete("delete from fuchuang.sample where user_id = #{userId} and sample_id = #{sampleId}")
    Integer deleteSample(String sampleId, String userId);
}
