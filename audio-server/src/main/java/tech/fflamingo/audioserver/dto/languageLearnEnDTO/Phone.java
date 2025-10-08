package tech.fflamingo.audioserver.dto.languageLearnEnDTO;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Phone {
    private String beg_pos;
    private String content;
    private String dp_message;
    private String end_pos;
    @JsonIgnore
    private String gwpp;
}
