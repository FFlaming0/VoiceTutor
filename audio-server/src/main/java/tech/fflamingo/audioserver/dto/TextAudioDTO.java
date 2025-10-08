package tech.fflamingo.audioserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @description 文本转语音接收请求DTO
 * @author FFlamingO
 * @date 2025-04-04 17:18:44
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextAudioDTO {
    private String text;
    private String speed;
    private String tone;
    private String sampleTxt;
    private String sampleURL;
    private String sampleId;
}
