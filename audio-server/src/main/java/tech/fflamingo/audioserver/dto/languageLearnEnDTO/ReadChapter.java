package tech.fflamingo.audioserver.dto.languageLearnEnDTO;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReadChapter {
    private String accuracy_score;
    private String beg_pos;
    private String content;
    private String end_pos;
    private String except_info;
    private String fluency_score;
    private String integrity_score;
    private String standard_score;
    private String is_rejected;
    @JsonIgnore
    private String reject_type;
    @JsonIgnore
    private String score_pattern;
    private String total_score;
    private String word_count;
    private List<Sentence> sentence;
}
