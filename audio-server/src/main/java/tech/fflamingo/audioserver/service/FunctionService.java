package tech.fflamingo.audioserver.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tech.fflamingo.audioserver.dto.AiHelperDTO;
import tech.fflamingo.audioserver.dto.SelfAdaptionDTO;
import tech.fflamingo.audioserver.dto.VitrualTeacherDTO;

import java.io.IOException;
import java.nio.file.Path;

/**
 *
 * @description 指定功能调用 - service
 * @author FFlamingO
 * @date 2025-02-08 16:28:22
 * @version 1.0.0
 */
public interface FunctionService {

    /**
     *
     * @description 文本转语音
     * @author FFlamingO
     * @date 2025-04-04 13:35:33
     * @param text 转换文本
     * @param audioURL 样本语音URL
     * @return 语音数据流
     */
    Flux<DataBuffer> textToAudio(String text, String speed, String tone, String audioURL, String sampleTxt, String authorization);

    Flux<DataBuffer> pptWithAudio(String ppt, String sampleURL, String sampleTxt, String authorization);

    Flux<DataBuffer> videoWithAudio(String originVideo, Integer transform, String sampleName, String authorization);

    void processMediaAsync(byte[] resultMediaByte, Path resultPath, String mediaPath, Path storePath, Integer type, String sampleId, String filename);

    Flux<DataBuffer> selfAdaption(SelfAdaptionDTO selfAdaptionDTO, String authorization);

    Flux<DataBuffer> aiHelperAudio(AiHelperDTO aiHelperDTO, String authorization) throws JsonProcessingException;

    Mono<String> languageLearn(String text, String userAudio, Boolean isChinese, String authorization);

    Flux<DataBuffer> languageLearnGenerator(String text, String authorization) throws IOException;

    Flux<String> aiHelperString(AiHelperDTO aiHelperDTO, String authorization) throws JsonProcessingException;

    Mono<ServerResponse> virtualTeacher(VitrualTeacherDTO vitrualTeacherDTO);
}
