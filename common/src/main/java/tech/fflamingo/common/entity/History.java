package tech.fflamingo.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.fflamingo.common.dto.HistoryDTO;

import java.time.LocalDateTime;

/**
 *
 * @description 历史记录实体类
 * @author FFlamingO
 * @date 2025-01-16 10:48:12
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class History {

    private Integer historyId;
    private String userId;
    private String sampleId;
    private String sampleUrl;
    private String sampleTxt;
    private String originName;
    private String origin;
    private String after;
    private Integer state;
    private Integer type;
    private LocalDateTime createTime;

    public History(HistoryDTO historyDTO, String userId, String sampleUrl, String sampleTxt) {
        this.historyId = historyDTO.getHistoryId();
        this.userId = userId;
        this.sampleId = historyDTO.getSampleId();
        this.sampleUrl = sampleUrl;
        this.sampleTxt = sampleTxt;
        this.originName = historyDTO.getOriginName();
        this.origin = historyDTO.getOrigin();
        this.after = historyDTO.getAfter();
        this.state = 0;
        this.type = historyDTO.getType();
        this.createTime = LocalDateTime.now();
    }
}
