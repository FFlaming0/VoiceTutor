package tech.fflamingo.historyserver.body;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextAudio {
    private Integer id;
    private Integer historyId;
    private String content;
    private String speed;
    private String tone;
}
