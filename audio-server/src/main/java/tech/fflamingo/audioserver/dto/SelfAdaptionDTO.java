package tech.fflamingo.audioserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SelfAdaptionDTO {
    private String text;
    private String dialect;
    private String tone;
    private String speed;
    private String description;
    private String sampleId;
    private String sampleURL;
}
