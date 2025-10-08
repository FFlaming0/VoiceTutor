package tech.fflamingo.audioserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoAudioDTO {
    private String originVideo;
    private Integer transform;
    private String sampleName;
}
