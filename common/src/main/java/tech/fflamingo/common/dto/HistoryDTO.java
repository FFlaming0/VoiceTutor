package tech.fflamingo.common.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.fflamingo.common.entity.History;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @description 历史记录相应信息类
 * @author FFlamingO
 * @date 2025-02-13 21:37:50
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
//@AllArgsConstructor
public class HistoryDTO {

    private Integer historyId;
    private String sampleId;
    private String originName;
    private String origin;
    private String after;
    private Integer type;

    public HistoryDTO(History history) {
        this.historyId = history.getHistoryId();
        this.sampleId = history.getSampleId();
        this.originName = history.getOriginName();
        this.origin = history.getOrigin();
        this.after = history.getAfter();
        this.type = history.getType();
    }

    public HistoryDTO(String sampleId, String originName, String origin, String after, Integer type) {
        this.sampleId = sampleId;
        this.originName = originName;
        this.origin = origin;
        this.after = after;
        this.type = type;
    }

    @JsonCreator // 显式声明构造函数为反序列化入口
    public HistoryDTO(
            @JsonProperty("historyId") Integer historyId,
            @JsonProperty("sampleId") String sampleId,
            @JsonProperty("originName") String originName,
            @JsonProperty("origin") String origin,
            @JsonProperty("after") String after,
            @JsonProperty("type") Integer type
    ) {
        this.historyId = historyId;
        this.sampleId = sampleId;
        this.originName = originName;
        this.origin = origin;
        this.after = after;
        this.type = type;
    }

    /**
     *
     * @description 将History批量转换为HistoryDTO
     * @author FFlamingO
     * @date 2025-02-13 21:52:28
     * @param histories 原history集合
     * @return HistoryDTO集合
     */
    public static List<HistoryDTO> historyList(List<History> histories) {
        return histories.stream()
                .map(HistoryDTO::new)
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
