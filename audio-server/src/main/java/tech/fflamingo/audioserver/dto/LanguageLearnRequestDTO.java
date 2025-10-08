package tech.fflamingo.audioserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LanguageLearnRequestDTO {
    private String text;
    private String userAudioURL;
    private Boolean inputType;
}
