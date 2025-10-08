package tech.fflamingo.audioserver.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import tech.fflamingo.audioserver.controller.FunctionController;
import tech.fflamingo.audioserver.dto.AiHelperDTO;
import tech.fflamingo.audioserver.dto.LanguageLearnDTO;
import tech.fflamingo.audioserver.dto.SelfAdaptionDTO;
import tech.fflamingo.audioserver.dto.VitrualTeacherDTO;
import tech.fflamingo.audioserver.service.FunctionService;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousFileChannel;
import java.nio.channels.CompletionHandler;
import java.nio.file.*;
import java.util.*;

import static tech.fflamingo.common.Constant.TypeConstant.*;

/**
 * @author FFlamingO
 * @version 1.0.0
 * @description 指定功能实现类
 * @date 2025-02-08 16:27:40
 */
@Data
@Service
public class FunctionServiceImpl implements FunctionService {

    @Resource(name = "mlWebClient")
    private WebClient webClient;
    @Resource(name = "fileManageWebClient")
    private WebClient fileClient;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    @Async("mediaTaskExecutor")
    @Deprecated
    public void processMediaAsync(
            byte[] resultMediaByte, Path resultPath, String media, Path storePath, Integer type,
            String sampleId, String filename) {
        try {
            // 1. 写入结果文件
            Files.write(
                    resultPath,
                    resultMediaByte,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE
            );

            // 2. 移动临时文件
            if (type == TXT_TO_AUDIO)
                Files.write(
                        storePath,
                        media.getBytes(),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE
                );
            else
                Files.move(Path.of(media), storePath, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public Flux<DataBuffer> textToAudio(String text, String speed, String tone, String audioURL, String sampleTxt, String authorization) {
        if (speed == null || tone == null)
            return mlClient(
                    "/tts_server_basic",
                    Map.of("text", text, "sampleTxt", sampleTxt),
                    Map.of("sample", audioURL),
                    webClient, authorization
            );
        else
            return mlClient(
                    "/tts_server_basic",
                    Map.of("text", text, "speed", speed, "tone", tone, "sampleTxt", sampleTxt),
                    Map.of("sample", audioURL),
                    webClient, authorization
            );

    }

    @Override
    public Flux<DataBuffer> pptWithAudio(String ppt, String sampleURL, String sampleTxt, String authorization) {
        return mlClient(
                "/ppt_server",
                Map.of("sampleTxt", sampleTxt),
                Map.of("ppt", ppt, "sample", sampleURL),
                webClient, authorization
        );
    }

    @Override
    public Flux<DataBuffer> selfAdaption(SelfAdaptionDTO selfAdaptionDTO, String authorization) {
        return mlClient(
                "/tts_server_emotion",
                selfAdaption2Map(selfAdaptionDTO),
                Map.of("sample", selfAdaptionDTO.getSampleURL()),
                webClient, authorization
        );
    }
    private static Map<String, String> selfAdaption2Map(SelfAdaptionDTO selfAdaptionDTO) {
        Map<String, String> resultMap = new HashMap<>();
        if (selfAdaptionDTO.getText() != null)
            resultMap.put("text", selfAdaptionDTO.getText());
        if (selfAdaptionDTO.getDialect() != null)
            resultMap.put("dialect", selfAdaptionDTO.getDialect());
        if (selfAdaptionDTO.getTone() != null)
            resultMap.put("tone", selfAdaptionDTO.getTone());
        if (selfAdaptionDTO.getSpeed() != null)
            resultMap.put("speed", selfAdaptionDTO.getSpeed());
        if (selfAdaptionDTO.getDescription() != null)
            resultMap.put("description", selfAdaptionDTO.getDescription());
        return resultMap;
    }

    @Override
    public Flux<DataBuffer> videoWithAudio(String originVideo, Integer transform, String sampleName, String authorization) {
        sampleName = switch (sampleName) {
            case "边江" -> "bianjiang";
            case "董卿" -> "dq_1";
            case "康辉" -> "kanghui";
            case "孙燕姿" -> "sunyanzi";
            case "吴磊" -> "wulei";
            default -> throw new FunctionController.InputErrorException("不合法的样本选择");
        };

        MultipartBodyBuilder multipartBodyBuilder = new MultipartBodyBuilder();
        multipartBodyBuilder.part("uploadFile", originVideo);
        multipartBodyBuilder.part("transform", transform);
        multipartBodyBuilder.part("sampleName", sampleName);

        return webClient.post()
                .uri(uriBuilder -> uriBuilder.path("/process_video").build())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(multipartBodyBuilder.build()))
                .retrieve()
                .bodyToFlux(DataBuffer.class);
    }

    @Override
    public Flux<DataBuffer> aiHelperAudio(AiHelperDTO aiHelperDTO, String authorization) throws JsonProcessingException {
        return mlClient(
                "/helper",
                Map.of("text", aiHelperDTO.getText(),
                        "audio", aiHelperDTO.getAudio(),
                        "isText", String.valueOf(false)
                ),
                Map.of(
                        "picture", objectMapper.writeValueAsString(aiHelperDTO.getPictures()),
                        "video", objectMapper.writeValueAsString(aiHelperDTO.getVideos())
                ),
                webClient, authorization
        );
    }

    @Override
    public Flux<String> aiHelperString(AiHelperDTO aiHelperDTO, String authorization) throws JsonProcessingException {
        Map<String, String> fileURLs = Map.of(
                "picture", objectMapper.writeValueAsString(aiHelperDTO.getPictures()),
                "video", objectMapper.writeValueAsString(aiHelperDTO.getVideos())
        );
        Map<String, String> body = Map.of("text", aiHelperDTO.getText(),
                "audio", aiHelperDTO.getAudio(),
                "isText", String.valueOf(true)
        );

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        body.forEach(builder::part);
        fileURLs.forEach(builder::part);

        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/helper")
                        .build())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .bodyToFlux(String.class)
                .flatMap(Flux::just);
    }

    @Override
    public Mono<String> languageLearn(String text, String userAudio, Boolean isChinese, String authorization) {
        MultipartBodyBuilder multipartBodyBuilder = new MultipartBodyBuilder();
        multipartBodyBuilder.part("userAudio", userAudio);
        multipartBodyBuilder.part("text", text);
        multipartBodyBuilder.part("isChinese", isChinese);
        return webClient.post()
                .uri(uriBuilder -> uriBuilder.path("/language_learn/v1").build())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(multipartBodyBuilder.build()))
                .retrieve().bodyToMono(String.class)
                .flatMap(languageLearnDTOJson -> {
                    System.out.println(languageLearnDTOJson);
                    try {
                        Map<String, String> resultMap = objectMapper.readValue(languageLearnDTOJson, new TypeReference<>() {});
                        LanguageLearnDTO languageLearnDTO = new LanguageLearnDTO(resultMap.get("score_json"), resultMap.get("results"));
                        return Mono.just(objectMapper.writeValueAsString(languageLearnDTO));
                    } catch (JsonProcessingException e) {
                        return Mono.error(new RuntimeException(e));
                    }
                });
    }

    @Override
    public Flux<DataBuffer> languageLearnGenerator(String text, String authorization) throws IOException {
        String sampleURL = "https://fuchuang-fflamingo.oss-accelerate.aliyuncs.com/sample/f0eff5f60018421a9eb1e187c00754d6e72fa13ec1b74b57a3754d0ddf517581.wav";
        String sampleTxt = "有一天,小明去超市买东西,结账时发现没带钱包,他对收银员说,我能不能用我的笑容支付?收银员微笑着回答,当然可以,但请记得,下次记得带上你的幽默感来补足差额。两人相视而笑,小明最后还是朋友帮忙解了围。";
        return mlClient(
                "/tts_server_basic",
                Map.of("text", text, "sampleTxt", sampleTxt),
                Map.of("sample", sampleURL),
                webClient, authorization)
                .doOnSubscribe(sub -> System.out.println("开始获取音频流")) // 确认订阅触发
                .doOnComplete(() -> System.out.println("音频流接收完成"))
                .publishOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<ServerResponse> virtualTeacher(VitrualTeacherDTO vitrualTeacherDTO) {
        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("user_input", vitrualTeacherDTO.getUserInput() == null ? "" : vitrualTeacherDTO.getUserInput());
        requestMap.put("avatar_name", vitrualTeacherDTO.getAvatarName() == null ? "" : vitrualTeacherDTO.getAvatarName());
        requestMap.put("avatar_voice", vitrualTeacherDTO.getAvatarVoice() == null ? "" : vitrualTeacherDTO.getAvatarVoice());
        requestMap.put("user_input_file", vitrualTeacherDTO.getUserInputFile() == null ? "" : vitrualTeacherDTO.getUserInputFile());

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        requestMap.forEach(builder::part);

        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/virtual-teacher")
                        .build())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(resultJson -> {
                    try {
                        Map<String, String> resultMap = objectMapper.readValue(resultJson, new TypeReference<>() {});
                        if (resultMap.get("status") != null && resultMap.get("status").equals("success"))
                            return ServerResponse.ok().bodyValue(resultMap.get("new_filename"));
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                    return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue("深度学习请求失败");
                });
    }

    /**
     * @param url       请求路径
     * @param body      请求体
     * @param fileURLs  附件路径
     * @param webClient WebClient
     * @return 数据流
     * @description 初始化POST请求的body
     * @author FFlamingO
     * @date 2025-03-19 16:51:07
     */
    private Flux<DataBuffer> mlClient(String url, Map<String, String> body, Map<String, String> fileURLs,
                                      WebClient webClient, String authorization) {
        MultipartBodyBuilder multipartBodyBuilder = new MultipartBodyBuilder();

        if (fileURLs != null && !fileURLs.isEmpty())
            fileURLs.forEach((key, value) -> multipartBodyBuilder.part(key, value).contentType(MediaType.TEXT_PLAIN));
        if (body != null && !body.isEmpty())
            body.forEach((key, value) -> multipartBodyBuilder.part(key, value).contentType(MediaType.TEXT_PLAIN));
        return webClient.post()
                .uri(uriBuilder -> uriBuilder.path(url).build())
                .body(BodyInserters.fromMultipartData(multipartBodyBuilder.build()))
                .retrieve()
                .bodyToFlux(DataBuffer.class)
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> writeFileAsync(Path path, ByteBuffer data) {
        return Mono.create(sink -> {
            try (AsynchronousFileChannel channel = AsynchronousFileChannel.open(path,
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {

                channel.write(data, 0, null, new CompletionHandler<Integer, Void>() {
                    @Override
                    public void completed(Integer result, Void attachment) {
                        sink.success(); // 写入成功 [[6]]
                    }

                    @Override
                    public void failed(Throwable exc, Void attachment) {
                        sink.error(exc); // 写入失败 [[6]]
                    }
                });
            } catch (IOException e) {
                sink.error(e);
            }
        });
    }
}