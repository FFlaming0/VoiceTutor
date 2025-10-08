package tech.fflamingo.audioserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LanguageLearnDTO {
    private String scoreJson;
    private String suggest;
}
