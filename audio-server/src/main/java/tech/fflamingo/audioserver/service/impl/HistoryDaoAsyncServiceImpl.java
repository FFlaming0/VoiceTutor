package tech.fflamingo.audioserver.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import tech.fflamingo.audioserver.controller.FunctionController;
import tech.fflamingo.audioserver.service.HistoryDaoAsyncService;
import tech.fflamingo.common.dto.HistoryDTO;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static tech.fflamingo.common.Constant.PathConstant.AUDIO;
import static tech.fflamingo.common.Constant.RedisConstant.HISTORY_USER_KEY;
import static tech.fflamingo.common.Constant.TypeConstant.TXT_TO_AUDIO;

@Service
public class HistoryDaoAsyncServiceImpl implements HistoryDaoAsyncService {

    @Resource
    private RabbitTemplate rabbitTemplate;
    @Resource
    private ObjectMapper objectMapper;
    @Resource(name = "fileManageWebClient")
    private WebClient fileClient;
    @Resource
    private StringRedisTemplate stringRedisTemplate;


    @Override
    @Async("mediaTaskExecutor")
    public void processMediaAsync(Path resultPath, String media, Path storePath, Integer type, String sampleId, String fileName, String userId) {
        try {
            if (type == TXT_TO_AUDIO)
                Files.writeString(
                        storePath,
                        media,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE
                );
            else
                Files.move(Path.of(media), storePath, StandardCopyOption.ATOMIC_MOVE);

            // 消息队列
            rabbitTemplate.convertAndSend("fuchuang.direct", "addHistory", Map.of(
                    "historyDTO", objectMapper.writeValueAsString(new HistoryDTO(
                            sampleId, fileName, storePath.toString(), resultPath.toString(), type
                    )),
                    "userId", userId
            ));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @Async("mediaTaskExecutor")
    public void newTextAudioHistory(String tempFile, String userId, String sampleId, String text, String speed, String tone,
                                    String sampleURL, String sampleTxt, String authorization, String type) {
        try {
            org.springframework.core.io.Resource resource = new FileSystemResource(tempFile);
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("result", resource).filename(String.valueOf(Path.of(tempFile).getFileName()));
            fileClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("http")
                            .host("114.55.110.226")
                            .port("20621")
                            .path("/files/upload/result")
                            .queryParam("path", AUDIO)
                            .build())
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .header("Authorization", authorization)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, response -> {
                        // 处理错误，如记录日志或抛出自定义异常
                        return Mono.error(new RuntimeException("Upload failed: " + response.statusCode()));
                    })
                    .bodyToMono(String.class)
                    .flatMap(url -> {
                        Integer intType = Integer.parseInt(type);
                        try {
                            HistoryDTO historyDTO = new HistoryDTO(sampleId, "", "", url, intType);
                            rabbitTemplate.convertAndSend("fuchuang.direct", "textAudioHistory", Map.of(
                                    "historyDTO", objectMapper.writeValueAsString(
                                            historyDTO
                                    ),
                                    "userId", userId,
                                    "text", text,
                                    "speed", speed,
                                    "tone", tone,
                                    "sampleURL", sampleURL,
                                    "sampleTxt", sampleTxt
                            ));
                        } catch (JsonProcessingException e) {
                            return Mono.error(new RuntimeException(e));
                        }

//                        stringRedisTemplate.opsForValue().set(HISTORY_USER_KEY + switch (intType) {
//                            case 0 -> "text-audio";
//                            case 1 -> "individuation";
//                            default -> throw new FunctionController.InputErrorException("类型错误");
//                        }, url, 20, TimeUnit.MINUTES);

                        // 根据类型生成键名
                        String typePrefix = switch (intType) {
                            case 0 -> "text-audio";
                            case 1 -> "individuation";
                            default -> throw new FunctionController.InputErrorException("类型错误");
                        };

                        // 生成自增ID
                        String idCounterKey = HISTORY_USER_KEY + userId + ":" + typePrefix + ":id_counter";
                        Long nextId = stringRedisTemplate.opsForValue().increment(idCounterKey);

                        // 构造带ID的JSON对象
                        Map<String, Object> entry = new HashMap<>();
                        entry.put("id", nextId);
                        entry.put("url", url);
                        String jsonEntry = null;
                        try {
                            jsonEntry = objectMapper.writeValueAsString(entry);
                        } catch (JsonProcessingException e) {
                            throw new RuntimeException(e);
                        }

                        // 插入到列表并设置过期时间
                        String listKey = HISTORY_USER_KEY + userId + ":" + typePrefix;
                        stringRedisTemplate.opsForList().rightPush(listKey, jsonEntry);
                        stringRedisTemplate.expire(listKey, 20, TimeUnit.MINUTES);

                        return Mono.just("成功");
                    })
                    .doFinally(signalType -> {
                        try {
                            Files.deleteIfExists(Path.of(tempFile));
                        } catch (IOException e) {
                            throw new FunctionController.FileSaveException("删除临时文件失败");
                        }
                    })
                    .subscribeOn(Schedulers.boundedElastic())
                    .subscribe();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
