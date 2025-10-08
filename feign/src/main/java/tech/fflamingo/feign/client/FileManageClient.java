package tech.fflamingo.feign.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;

/**
 *
 * @description FeignClient - file-server
 * @author FFlamingO
 * @date 2025-03-31 22:07:08
 * @version 1.0.0
 */
@FeignClient(name = "file-server")
public interface FileManageClient {
    @GetMapping("/files/manage/download")
    ResponseEntity<byte[]> download(@RequestParam(value = "URL") String objectURL);

    @PutMapping("/files/manage/move")
    ResponseEntity<String> moveOSS(@RequestParam(value = "origin") String originURL,
                                   @RequestParam(value = "targetPath") String targetPath);

    @DeleteMapping("/files/manage/delete")
    ResponseEntity<String> deleteOSS(@RequestParam(value = "deleteURL") String deleteURL);
}
