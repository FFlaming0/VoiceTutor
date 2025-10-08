package tech.fflamingo.audioserver.dto.languageLearnEnDTO;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Word {
    private String beg_pos;
    private String content;
    private String dp_message;
    private String end_pos;
    private String global_index;
    private String index;
    private String property;
    private String total_score;
    @JsonIgnore
    private String pitch;
    private String pitch_beg;
    private String pitch_end;
    private String werr_msg;
    private List<Syll> syll;
}
