package tech.fflamingo.historyserver.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.fflamingo.common.dto.HistoryDTO;
import tech.fflamingo.common.entity.History;
import tech.fflamingo.historyserver.body.DeleteBody;
import tech.fflamingo.historyserver.body.TextAudioHistoryDTO;
import tech.fflamingo.historyserver.mapper.HistoryDaoMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static tech.fflamingo.common.Constant.TypeConstant.*;

/**
 *
 * @description 历史记录 - 控制层
 * @author FFlamingO
 * @date 2025-02-13 20:32:58
 * @version 1.0.0
 */
@RestController
@RequestMapping("/dao/history")
public class HistoryController {

    @Resource
    private HistoryDaoMapper historyDaoMapper;
    @Resource
    private HttpServletRequest request;
    @Resource
    private ObjectMapper objectMapper;


    /**
     *
     * @description 查询历史记录
     * @author FFlamingO
     * @date 2025-02-19 21:02:55
     * @param historyType 历史记录类型
     * @param page 页码(一次性最多加载50条)
     * @return 历史记录的集合
     */
    @GetMapping
    public ResponseEntity<String> getHistoryList(
                                         @RequestParam(value = "type", defaultValue = "-1", required = false) Integer historyType,
                                         @RequestParam(value = "page", defaultValue = "1") Integer page) {
        String userId = request.getHeader("X-User-Id");
        List<History> histories;
        Integer total;
        if (historyType.equals(DEFAULT_TYPE)) {
            histories = historyDaoMapper.selectHistoryByUserId(userId, (page - 1) * 50);
            total = historyDaoMapper.getHistoryNum(userId);
        } else {
            histories = historyDaoMapper.selectHistoryByUserIdAndType(userId, historyType, (page - 1) * 50);
            total = historyDaoMapper.getHistoryNumWithType(userId, historyType);
        }

        try {
            return ResponseEntity.ok().body(objectMapper.writeValueAsString(
                    new HashMap<>(Map.of("total", total, "list", HistoryDTO.historyList(histories)))
            ));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * @description 获取文本转语音历史记录列表
     * @author FFlamingO
     * @date 2025-04-04 18:00:02
     * @return 文本转语音历史记录列表
     */
    @GetMapping("/text-audio/standard")
    public ResponseEntity<?> getTextAudioHistory(@RequestParam(value = "page", defaultValue = "1") Integer page) {
        String userId = request.getHeader("X-User-Id");
        Integer total = historyDaoMapper.getHistoryNumWithType(userId, 0);

        List<History> historyList = historyDaoMapper.getTextAudioHistoryByUserId(userId, (page - 1) * 50, 0);
        List<TextAudioHistoryDTO> historyDTOs = new ArrayList<>();
        historyList.parallelStream().forEach(
                history -> historyDTOs.add(new TextAudioHistoryDTO(
                        history, historyDaoMapper.getTextAudiobyHistoryId(history.getHistoryId())
                )));
        try {
            return ResponseEntity.ok(Map.of(
                    "total", total,
                    "historyList", objectMapper.writeValueAsString(historyDTOs)
            ));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/text-audio/individuation")
    public ResponseEntity<?> getTextAudioHistory_(@RequestParam(value = "page", defaultValue = "1") Integer page) {
        String userId = request.getHeader("X-User-Id");
        Integer total = historyDaoMapper.getHistoryNumWithType(userId, 1);

        List<History> historyList = historyDaoMapper.getTextAudioHistoryByUserId(userId, (page - 1) * 50, 1);
        List<TextAudioHistoryDTO> historyDTOs = new ArrayList<>();
        historyList.parallelStream().forEach(
                history -> historyDTOs.add(new TextAudioHistoryDTO(
                        history, historyDaoMapper.getTextAudiobyHistoryId(history.getHistoryId())
                )));
        try {
            return ResponseEntity.ok(Map.of(
                    "total", total,
                    "historyList", objectMapper.writeValueAsString(historyDTOs)
            ));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Deprecated
    @GetMapping("/detail")
    public ResponseEntity<HistoryDTO> getHistoryDetail(@RequestParam(value = "historyId") Integer historyId,
                                           @RequestParam(value = "historyType") Integer historyType) {
        History history = historyDaoMapper.selectHistoryByHistoryId(
                request.getHeader("X-User-Id"), historyId, historyType
        );
        // TODO 前端解析时需要将开头的./删去
        if (history.getType().equals(TXT_TO_AUDIO)) {
            try {
                history.setOrigin(Files.readString(Path.of(history.getOrigin())));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return ResponseEntity.ok().body(new HistoryDTO(history));
    }

    /**
     *
     * @deprecated 改用消息队列，将该方法废弃
     * @description 新增历史记录
     * @author FFlamingO
     * @date 2025-03-20 19:35:48
     * @param historyDTO 历史记录类型
     * @return 无
     */
    @Deprecated
    @PostMapping("/new")
    public ResponseEntity<String> addHistory(@RequestBody HistoryDTO historyDTO) {
        historyDaoMapper.newHistory(historyDTO, request.getHeader("X-User-Id"), LocalDateTime.now());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteHistory(@RequestBody DeleteBody body) {
        if (!body.getAll() && (body.getIds() == null || body.getIds().isEmpty()))
            return ResponseEntity.badRequest().body("请选择删除的记录");

        String userId = request.getHeader("X-User-Id");

        int num = body.getAll() ? historyDaoMapper.deleteHistory(userId) : historyDaoMapper.deleteHistoryById(body.getIds(), userId);
        return ResponseEntity.ok().body(String.valueOf(num));
    }
}

