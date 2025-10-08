package tech.fflamingo.feign.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tech.fflamingo.common.dto.HistoryDTO;
import tech.fflamingo.feign.config.FeignConfig;

/**
 *
 * @description FeignClient - history-server
 * @author FFlamingO
 * @date 2025-02-08 15:35:38
 * @version 1.0.0
 */
@FeignClient(name = "dao-history-server")
//@FeignClient(name = "dao-history-server", configuration = FeignConfig.class)
public interface HistoryDaoClient {

    @PostMapping("/dao/history/new")
    ResponseEntity<String> addHistory(@RequestBody HistoryDTO historyDTO);

}
