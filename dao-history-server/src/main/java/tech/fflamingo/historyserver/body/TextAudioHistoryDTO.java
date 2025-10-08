package tech.fflamingo.historyserver.body;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.fflamingo.common.entity.History;

/**
 *
 * @description 文本转语音历史记录DTO
 * @author FFlamingO
 * @date 2025-04-04 17:35:26
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextAudioHistoryDTO {
    private Integer historyId;
    private String sampleId;
    private String sampleURL;
    private String sampleTxt;
    private String text;
    private String after;
    private Integer speed;
    private String tone;

    public TextAudioHistoryDTO(History history, TextAudio textAudio) {
        this.historyId = history.getHistoryId();
        this.sampleId = history.getSampleId();
        this.sampleURL = history.getSampleUrl();
        this.sampleTxt = history.getSampleTxt();
        this.text = textAudio.getContent();
        this.after = history.getAfter();
//        this.speed = Integer.parseInt(textAudio.getSpeed());
        this.speed = (textAudio.getSpeed() == null || textAudio.getSpeed().isEmpty()) ? 3 : Integer.parseInt(textAudio.getSpeed());
        this.tone = textAudio.getTone();
    }
}
