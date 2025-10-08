package tech.fflamingo.historyserver.listener;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tech.fflamingo.common.dto.HistoryDTO;
import tech.fflamingo.common.entity.History;
import tech.fflamingo.historyserver.mapper.HistoryDaoMapper;

import java.time.LocalDateTime;
import java.util.Map;

/**
 *
 * @description 消息队列监听层
 * @author FFlamingO
 * @date 2025-03-20 20:01:26
 * @version 1.0.0
 */
@Component
public class HistoryMessageConsumer {

    @Resource
    HistoryDaoMapper historyDaoMapper;
    @Resource
    private ObjectMapper objectMapper;


    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "direct.historyQueue"),
            exchange = @Exchange(name = "fuchuang.direct"),
            key = {"addHistory"}
    ))
    public void listenHistoryDaoDirectQueue(Map<String, String> queryMap) throws JsonProcessingException {
        HistoryDTO historyDTO = objectMapper.readValue(queryMap.get("historyDTO"), HistoryDTO.class);
        String userId = queryMap.get("userId");
        historyDaoMapper.newHistory(historyDTO, userId, LocalDateTime.now());
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "direct.text_audio_Queue"),
            exchange = @Exchange(name = "fuchuang.direct"),
            key = {"textAudioHistory"}
    ))
    public void listenTextAudioHistoryDirectQueue(Map<String, String> queryMap) throws JsonProcessingException {
        System.out.println("添加文本转语音历史记录");
        HistoryDTO historyDTO = objectMapper.readValue(queryMap.get("historyDTO"), HistoryDTO.class);
        String userId = queryMap.get("userId");
        String text = queryMap.get("text");
        String speed = queryMap.get("speed");
        String tone = queryMap.get("tone");
        String sampleURL = queryMap.get("sampleURL");
        String sampleTxt = queryMap.get("sampleTxt");
        History history = new History(historyDTO, userId, sampleURL, sampleTxt);
        historyDaoMapper.newHistory_(history);
        historyDaoMapper.newTextAudioHistory(history.getHistoryId(), text, speed, tone);
    }

}
