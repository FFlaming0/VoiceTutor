package tech.fflamingo.audioserver.controller;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.opencv.video.Video;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.*;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;
import reactor.core.scheduler.Schedulers;
import tech.fflamingo.audioserver.dto.*;
import tech.fflamingo.audioserver.service.FunctionService;
import tech.fflamingo.audioserver.service.HistoryDaoAsyncService;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousFileChannel;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static tech.fflamingo.common.Constant.PathConstant.*;
import static tech.fflamingo.common.Constant.RedisConstant.LOGIN_USER_KEY;
import static tech.fflamingo.common.Constant.TypeConstant.*;

/**
 *
 * @description 相关 ml 功能调用
 * @author FFlamingO
 * @date 2025-02-03 15:51:54
 * @version 1.0.0
 */
@RestController
@RequestMapping("/work/work")
@SuppressWarnings({"ClassEscapesDefinedScope"})
public class FunctionController {

    @Resource
    private FunctionService function;
    @Resource
    private HistoryDaoAsyncService historyDaoAsync;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource(name = "fileManageWebClient")
    private WebClient fileClient;



    /**
     *
     * @description 文本转语音
     * @author FFlamingO
     * @date 2025-04-04 13:23:08
     * @return 流式语音数据
     */
    @PostMapping("/text-audio")
    public Flux<DataBuffer> text_audio(@RequestBody TextAudioDTO textAudioDTO,
                                       ServerWebExchange exchange) throws IOException {
//        throw new MlStopException("深度学习服务器暂未开放");
        ServerHttpRequest request = exchange.getRequest();
        String userId = request.getHeaders().getFirst("X-User-Id");
        String authorization = request.getHeaders().getFirst("Authorization");
        String tempFile = TEMP + userId + uuidGenerator() + ".mp3";

        Path path = Path.of(tempFile);
        AsynchronousFileChannel fileChannel = AsynchronousFileChannel.open(
                path, StandardOpenOption.WRITE, StandardOpenOption.CREATE);

        return function.textToAudio(textAudioDTO.getText(), textAudioDTO.getSpeed(), textAudioDTO.getTone(),
                        textAudioDTO.getSampleURL(), textAudioDTO.getSampleTxt(), authorization)
                .doOnSubscribe(sub -> System.out.println("开始获取音频流")) // 确认订阅触发
                .publishOn(Schedulers.boundedElastic()) // 确认订阅触发
                .doOnNext(dataBuffer -> {
                            ByteBuffer byteBuffer = dataBuffer.toByteBuffer();
                            try {
                                fileChannel.write(byteBuffer, fileChannel.size());
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                )
                .doOnComplete(() -> System.out.println("音频流接收完成"))
                .doFinally(signalType -> {
                    if (signalType == SignalType.ON_COMPLETE) {
                        historyDaoAsync.newTextAudioHistory(tempFile, userId, textAudioDTO.getSampleId(), textAudioDTO.getText(),
                                textAudioDTO.getSpeed(), textAudioDTO.getTone(), textAudioDTO.getSampleURL(), textAudioDTO.getSampleTxt(),
                                request.getHeaders().getFirst("Authorization"), "0");
                    }
                    try {
                        fileChannel.close();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });

    }

    /**
     *
     * @description 个性化文本转语音输出
     * @author FFlamingO
     * @date 2025-04-05 17:41:56
     * @param textAudioDTO
     * @param exchange
     * @return 流式语音数据
     */
    @PostMapping(value = "/text-audio/individuation")
    public Flux<DataBuffer> text_audio_individuation(@RequestBody TextAudioDTO textAudioDTO,
                                                     ServerWebExchange exchange) throws IOException {
//        throw new MlStopException("深度学习服务器暂未开放");
        textAudioDTO.setSpeed("");
        textAudioDTO.setTone("");
        ServerHttpRequest request = exchange.getRequest();
        String userId = request.getHeaders().getFirst("X-User-Id");
        String authorization = getAuthorization(exchange);
        String tempFile = TEMP + userId + uuidGenerator() + ".mp3";

        Path path = Path.of(tempFile);
        AsynchronousFileChannel fileChannel = AsynchronousFileChannel.open(
                path, StandardOpenOption.WRITE, StandardOpenOption.CREATE);

        return function.textToAudio(textAudioDTO.getText(), textAudioDTO.getSpeed(), textAudioDTO.getTone(),
                        textAudioDTO.getSampleURL(), textAudioDTO.getSampleTxt(), authorization)
                .doOnSubscribe(sub -> System.out.println("开始获取音频流")) // 确认订阅触发
                .publishOn(Schedulers.boundedElastic()) // 确认订阅触发
                .doOnNext(dataBuffer -> {
                            ByteBuffer byteBuffer = dataBuffer.toByteBuffer();
                            try {
                                fileChannel.write(byteBuffer, fileChannel.size());
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                )
                .doOnComplete(() -> System.out.println("音频流接收完成")) // 确认流正常结束
                .doFinally(signalType -> {
                    if (signalType == SignalType.ON_COMPLETE) {
                        historyDaoAsync.newTextAudioHistory(tempFile, userId, textAudioDTO.getSampleId(), textAudioDTO.getText(),
                                textAudioDTO.getSpeed(), textAudioDTO.getTone(), textAudioDTO.getSampleURL(), textAudioDTO.getSampleTxt(),
                                request.getHeaders().getFirst("Authorization"), "1");

                    }
                    try {
                        fileChannel.close();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    /**
     *
     * @description 有声课件制作
     * @author FFlamingO
     * @date 2025-04-05 20:00:33
     * @param mediaHandler
     * @param exchange
     * @return
     */
    @PostMapping("/ppt")
    public Mono<String> ppt_audio(@RequestBody MediaHandler mediaHandler,
                                  ServerWebExchange exchange) throws IOException {
//        throw new MlStopException("深度学习服务器暂未开放");
        String authorization = exchange.getRequest().getHeaders().getFirst("Authorization");
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
        String tempFile = TEMP + userId + String.join("", UUID.randomUUID().toString().split("-")) + ".pptx";

        Path path = Path.of(tempFile);
        AsynchronousFileChannel fileChannel = AsynchronousFileChannel.open(
                path, StandardOpenOption.WRITE, StandardOpenOption.CREATE);

        return function.pptWithAudio(mediaHandler.getMedia(), mediaHandler.getSampleURL(), mediaHandler.getSampleTxt(), getAuthorization(exchange))
                .doOnSubscribe(sub -> System.out.println("开始获取PPT流")) // 确认订阅触发
                .publishOn(Schedulers.boundedElastic()) // 确认订阅触发
                .doOnNext(dataBuffer -> {
                            ByteBuffer byteBuffer = dataBuffer.toByteBuffer();
                            try {
                                fileChannel.write(byteBuffer, fileChannel.size());
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                )
                .doOnComplete(() -> System.out.println("PPT流接收完成"))
                .then(Mono.defer(() -> {
                    MultipartBodyBuilder builder = new MultipartBodyBuilder();
                    try {
                        builder.part("result", new InputStreamResource(
                                new FileInputStream(tempFile)
                        )).filename(Paths.get(tempFile).getFileName().toString());
                    } catch (FileNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                    return fileClient.post()
                            .uri(uriBuilder -> uriBuilder
                                    .scheme("http")
                                    .host("114.55.110.226")
                                    .port(20621)
                                    .path("/files/upload/result")
                                    .queryParam("path", PPT)
                                    .build())
                            .header("Authorization", getAuthorization(exchange))
                            .contentType(MediaType.MULTIPART_FORM_DATA)
                            .body(BodyInserters.fromMultipartData(builder.build()))
                            .retrieve()
                            .bodyToMono(String.class);
                }))
                .publishOn(Schedulers.boundedElastic())
                .doFinally(signalType -> {
                    try {
                        fileChannel.close();
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    /**
     *
     * @description 情感自适应
     * @author FFlamingO
     * @date 2025-04-06 1:12:31
     * @param selfAdaptionDTO
     * @param exchange
     * @return
     */
    @PostMapping("/text-audio/self-adaption")
    public Flux<DataBuffer> selfAdaption(@RequestBody SelfAdaptionDTO selfAdaptionDTO,
                                         ServerWebExchange exchange) throws IOException {
//        throw new MlStopException("深度学习服务器暂未开放");
        ServerHttpRequest request = exchange.getRequest();
        String userId = request.getHeaders().getFirst("X-User-Id");
        String tempFile = TEMP + userId + uuidGenerator() + ".mp3";

        Path path = Path.of(tempFile);
        AsynchronousFileChannel fileChannel = AsynchronousFileChannel.open(
                path, StandardOpenOption.WRITE, StandardOpenOption.CREATE);

        return function.selfAdaption(selfAdaptionDTO, getAuthorization(exchange))
                .doOnSubscribe(sub -> System.out.println("开始获取音频流")) // 确认订阅触发
                .publishOn(Schedulers.boundedElastic()) // 确认订阅触发
                .doOnNext(dataBuffer -> {
                            ByteBuffer byteBuffer = dataBuffer.toByteBuffer();
//                    System.out.println("接收到数据块，大小: " + dataBuffer.readableByteCount());
                            try {
                                fileChannel.write(byteBuffer, fileChannel.size());
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                )
                .doOnComplete(() -> System.out.println("音频流接收完成"))
                .doFinally(signalType -> {
                    try {
                        fileChannel.close();

                        MultipartBodyBuilder builder = new MultipartBodyBuilder();
                        builder.part("result", new InputStreamResource(
                                new FileInputStream(tempFile)
                        )).filename(Paths.get(tempFile).getFileName().toString());
                        fileClient.post()
                                .uri(uriBuilder -> uriBuilder
                                        .scheme("http")
                                        .host("114.55.110.226")
                                        .port(20621)
                                        .path("/files/upload/result")
                                        .queryParam("path", AUDIO)
                                        .build())
                                .header("Authorization", getAuthorization(exchange))
                                .contentType(MediaType.MULTIPART_FORM_DATA)
                                .body(BodyInserters.fromMultipartData(builder.build()))
                                .retrieve()
                                .bodyToMono(String.class)
                                .flatMap(url -> {
                                    stringRedisTemplate.opsForValue().set(LOGIN_USER_KEY + userId + "self-adaption", url, 20, TimeUnit.MINUTES);
                                    return Mono.empty();
                                })
                                .doFinally(signalType1 -> {
                                    try {
                                        Files.deleteIfExists(path);
                                    } catch (IOException e) {
                                        throw new RuntimeException(e);
                                    }
                                })
                                .subscribeOn(Schedulers.boundedElastic())
                                .subscribe();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    /**
     *
     * @description 视频声音置换
     * @author FFlamingO
     * @date 2025-04-11 19:27:36
     * @param videoAudioDTO
     * @param response
     * @return
     */
    @PostMapping(value = "/video-audio", produces = "video/mp4")
    public Flux<DataBuffer> videoAudio(@RequestBody VideoAudioDTO videoAudioDTO,
                                       ServerWebExchange exchange,
                                       ServerHttpResponse response) {
//        throw new MlStopException("深度学习服务器暂未开放");
        String sampleName = videoAudioDTO.getSampleName();
        if (sampleName == null)
            throw new InputErrorException("不合法的样本选择");

        response.getHeaders().set(HttpHeaders.CONTENT_TYPE, "video/mp4");
        response.getHeaders().set(HttpHeaders.TRANSFER_ENCODING, "chunked");
        response.getHeaders().set("X-Content-Type-Options", "nosniff");
        response.getHeaders().set("Accept-Ranges", "bytes");

        return function.videoWithAudio(videoAudioDTO.getOriginVideo(), videoAudioDTO.getTransform(), sampleName, getAuthorization(exchange))
                .publishOn(Schedulers.boundedElastic())
                .doOnSubscribe(subscription -> System.out.println("开始传输视频数据"))
                .doOnError(e -> {
                    throw new RuntimeException("传输过程报错");
                })
                .doFinally(signalType -> {
                    System.out.println("视频数据传输完毕");
                });
    }

//    private Flux<DataBuffer> splitByMp4Atoms(Flux<DataBuffer> dataBufferFlux) {
//        return dataBufferFlux
//                // 1. 合并多个 DataBuffer 为连续字节流
//                .bufferUntil(buffer -> {
//                    // 2. 检测原子边界
//                    ByteBuffer byteBuffer = ByteBuffer.allocate(buffer.readableByteCount());
//                    buffer.toByteBuffer(byteBuffer);
//                    byteBuffer.flip();
//
//                    // 3. 解析 MP4 原子头（前 4 字节为大端长度）
//                    if (byteBuffer.remaining() < 4) return false; // 数据不足
//                    int atomLength = byteBuffer.getInt(0); // 原子总长度（含头）
//
//                    // 4. 检查是否包含完整原子
//                    return atomLength <= byteBuffer.remaining();
//                })
//                // 5. 合并 Buffer 列表为单个 DataBuffer
//                .concatMap(this::mergeDataBuffers);
//    }
//
//    private Flux<DataBuffer> mergeDataBuffers(List<DataBuffer> buffers) {
//        int totalSize = buffers.stream().mapToInt(DataBuffer::readableByteCount).sum();
//        DataBuffer merged = new DefaultDataBufferFactory().allocateBuffer(totalSize);
//        buffers.forEach(merged::write);
//        return Flux.just(merged);
//    }

    private Flux<DataBuffer> splitByFMP4Segments(Flux<DataBuffer> dataBufferFlux) {
        return dataBufferFlux
                .bufferUntil(buffer -> {
                    // 关键修正2：检测完整的 fMP4 片段（moof + mdat）
                    ByteBuffer byteBuffer = ByteBuffer.allocate(buffer.readableByteCount());
                    buffer.toByteBuffer(byteBuffer);
                    byteBuffer.flip();

                    // 检查是否包含 moof 和 mdat 原子对
                    return isCompleteSegment(byteBuffer);
                })
                .concatMap(this::mergeBuffersWithBackpressure); // 处理背压 [[3]]
    }

    private boolean isCompleteSegment(ByteBuffer buffer) {
        if (buffer.remaining() < 16) return false; // 最小 moof + mdat 头长度

        // 解析 moof 原子
        int moofLength = parseAtomLength(buffer, 0);
        if (moofLength == -1 || !isAtomType(buffer, 0, "moof")) return false;

        // 解析后续的 mdat 原子
        int mdatPosition = moofLength;
        if (buffer.remaining() < mdatPosition + 8) return false;
        int mdatLength = parseAtomLength(buffer, mdatPosition);
        return mdatLength != -1 && isAtomType(buffer, mdatPosition, "mdat");
    }

    private int parseAtomLength(ByteBuffer buffer, int offset) {
        if (buffer.remaining() < offset + 4) return -1;
        int length = buffer.getInt(offset);
        if (length == 1) { // 处理 8 字节扩展长度 [[6]]
            if (buffer.remaining() < offset + 8) return -1;
            return (int) buffer.getLong(offset);
        }
        return length;
    }

    private boolean isAtomType(ByteBuffer buffer, int offset, String type) {
        if (buffer.remaining() < offset + 8) return false;
        byte[] typeBytes = new byte[4];
        buffer.position(offset + 4);
        buffer.get(typeBytes);
        return new String(typeBytes, StandardCharsets.UTF_8).equals(type);
    }

    private Flux<DataBuffer> mergeBuffersWithBackpressure(List<DataBuffer> buffers) {
        // 关键修正3：零拷贝合并并处理背压 [[3]]
        DataBuffer merged = new DefaultDataBufferFactory().join(buffers);
        return Flux.just(merged)
                .doOnDiscard(DataBuffer.class, DataBufferUtils::release)
                .onBackpressureBuffer();
    }

    @PostMapping("/virtual-teacher")
    public Mono<ServerResponse> virtualTeacher(@RequestBody VitrualTeacherDTO vitrualTeacherDTO) {
        throw new MlStopException("深度学习服务器暂未开放");
//        return function.virtualTeacher(vitrualTeacherDTO);
    }

    /**
     *
     * @description 智能语音助手
     * @author FFlamingO
     * @date 2025-04-06 2:32:37
     * @param aiHelperDTO
     * @param exchange
     * @return
     */
    @PostMapping("/helper/text")
    public Flux<String> aiHelperString(@RequestBody AiHelperDTO aiHelperDTO,
                                               ServerWebExchange exchange) throws JsonProcessingException {
//        throw new MlStopException("深度学习服务器暂未开放");
        return function.aiHelperString(aiHelperDTO, getAuthorization(exchange));
    }
    @PostMapping("/helper/audio")
    public Flux<DataBuffer> aiHelperAudio(@RequestBody AiHelperDTO aiHelperDTO,
                                          ServerWebExchange exchange) throws JsonProcessingException {
        return function.aiHelperAudio(aiHelperDTO, getAuthorization(exchange));
//        throw new MlStopException("深度学习服务器暂未开放");
    }

    @PostMapping("/language-learn")
    public Mono<String> languageLearn(@RequestBody LanguageLearnRequestDTO requestDTO,
                                              ServerWebExchange exchange) {
        return function.languageLearn(requestDTO.getText(), requestDTO.getUserAudioURL(), requestDTO.getInputType(), getAuthorization(exchange));
//        throw new MlStopException("深度学习服务器暂未开放");
    }

    @PostMapping("/language-learn/generate")
    public Flux<DataBuffer> generateLearnAudio(@RequestBody TextAudioDTO textAudioDTO,
                                               ServerWebExchange exchange) throws IOException {
        return function.languageLearnGenerator(textAudioDTO.getText(), getAuthorization(exchange));
//        throw new MlStopException("深度学习服务器暂未开放");
    }

    private static String getAuthorization(ServerWebExchange exchange) {
        return exchange.getRequest().getHeaders().getFirst("Authorization");
    }

    private static Flux<DataBuffer> getStaticResource(String path) {
        return DataBufferUtils.read(
                Path.of(TEMP + path),
                DefaultDataBufferFactory.sharedInstance,
                DefaultDataBufferFactory.DEFAULT_INITIAL_CAPACITY
        );
    }

    /**
     *
     * @description 生成UUID字符串
     * @author FFlamingO
     * @date 2025-03-20 21:57:53
     * @return String
     */
    private static String uuidGenerator() {
        return String.join("", UUID.randomUUID().toString().split("-"));
    }

    /**
     *
     * @description 自定义资源处理类
     * @author FFlamingO
     * @date 2025-03-13 17:56:57
     * @version 1.0.0
     */
    @Data
    @NoArgsConstructor
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    static class MediaHandler {
        private String media;
        private String sampleId;
        private String sampleURL;
        private String sampleTxt;
        private String filename;

        @JsonCreator
        public MediaHandler(
                @JsonProperty("media") String media,
                @JsonProperty("sampleId") String sampleId,
                @JsonProperty("sampleURL") String sampleURL,
                @JsonProperty("sampleTxt") String sampleTxt,
                @JsonProperty("filename") String filename
        ) {
            this.media = media;
            this.sampleId = sampleId;
            this.sampleURL = sampleURL;
            this.sampleTxt = sampleTxt;
            this.filename = filename;
        }
    }

    /**
     *
     * @description 全局异常处理类
     * @author FFlamingO
     * @date 2025-03-19 15:07:32
     * @version 1.0.0
     */
    @ControllerAdvice
    public static class GlobalExceptionHandler {
        @ExceptionHandler(ResponseStatusException.class)
        public Mono<ServerResponse> handleResponseStatusException(ResponseStatusException ex) {
            return ServerResponse.status(ex.getStatusCode())
                    .contentType(MediaType.TEXT_PLAIN)
                    .bodyValue(ex.getMessage());
        }

        @ExceptionHandler(InputErrorException.class)
        public Mono<ServerResponse> handleInputErrorException(InputErrorException inputErrorException) {
            return ServerResponse.badRequest().contentType(MediaType.TEXT_PLAIN).bodyValue(inputErrorException.getMessage());
        }

        @ExceptionHandler(MlStopException.class)
        public Mono<ServerResponse> handleMlStopException(MlStopException e) {
            return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.TEXT_PLAIN).bodyValue(e.getMessage());
        }
    }

    public  static class InputErrorException extends RuntimeException {
        public InputErrorException(String message) {super(message);}
    }

    public static class MlStopException extends RuntimeException {
        public MlStopException(String message) {super(message);}
    }

    public static class FileSaveException extends RuntimeException {
        public FileSaveException(String message) {
            super(message);
        }
    }
}

