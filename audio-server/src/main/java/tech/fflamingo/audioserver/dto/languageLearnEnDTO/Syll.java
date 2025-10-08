package tech.fflamingo.audioserver.dto.languageLearnEnDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Syll {
    private String beg_pos;
    private String content;
    private String end_pos;
    private String serr_msg;
    private String syll_accent;
    private String syll_score;
    private List<Phone> phone;
}
