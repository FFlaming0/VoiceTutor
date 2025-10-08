package tech.fflamingo.audioserver.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 * @description 智能语音助手DTO
 * @author FFlamingO
 * @date 2025-04-06 1:31:37
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiHelperDTO {
    private String text;
    private String audio;
    private List<String> pictures;
    private List<String> videos;
//    private Boolean outputType;

//    public String getAudio() {
//        try {
//            return objectMapper.writeValueAsString(audio);
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    public String getPictures() {
//        try {
//            return objectMapper.writeValueAsString(pictures);
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public String getVideos() {
//        try {
//            return objectMapper.writeValueAsString(videos);
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @Override
//    public String toString() {
//        return "AiHelperDTO{" +
//                "text='" + text + '\'' +
//                ", audio=" + this.getAudio() +
//                ", pictures=" + this.getPictures() +
//                ", videos=" + this.getPictures() +
//                ", outputType=" + outputType +
//                '}';
//    }
}
