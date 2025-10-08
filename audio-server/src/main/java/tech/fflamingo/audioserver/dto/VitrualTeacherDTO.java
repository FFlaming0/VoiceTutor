package tech.fflamingo.audioserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VitrualTeacherDTO {
    private String userInput;
    private String avatarName;
    private String avatarVoice;
    private String userInputFile;
}
