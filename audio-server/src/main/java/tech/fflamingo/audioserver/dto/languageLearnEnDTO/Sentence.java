package tech.fflamingo.audioserver.dto.languageLearnEnDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sentence {
    private String beg_pos;
    private String content;
    private String end_pos;
    private String accuracy_score;
    private String fluency_score;
    private String standard_score;
    private String index;
    private String total_score;
    private String word_count;
    private List<Word> word;
}
