package tech.fflamingo.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 *
 * @description 样本库实体类
 * TODO 属性待完善
 * @author FFlamingO
 * @date 2025-02-08 16:40:45
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sample {

    private String sampleId;
    @JsonIgnore
    private String userId;
    private String sampleName;
    private String remark;
    private String language;
    private String dialect;
    private String tone;
    private String gender;
    private String originAudio;
    private String txt;
    @JsonIgnore
    private LocalDateTime time;

}
