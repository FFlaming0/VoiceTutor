package tech.fflamingo.fileserver.controller;

import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.OSSObjectSummary;
import com.aliyun.oss.model.ObjectListing;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import tech.fflamingo.fileserver.utils.AliOSSUtils;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static tech.fflamingo.common.Constant.RedisConstant.LOGIN_USER_KEY;


@RestController
@RequestMapping("/files/manage")
public class FileManageController {

    @Resource
    private AliOSSUtils aliOSSUtils;
    @Resource
    private StringRedisTemplate stringRedisTemplate;


    @GetMapping("/download")
    public ResponseEntity<byte[]> download(@RequestParam(value = "URL") String objectURL) {

        try (OSSObject download = aliOSSUtils.download(objectURL);) {
//            System.out.println(Arrays.toString(download.getObjectContent().readAllBytes()));
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.getKey() + "\"")
                    .body(download.getObjectContent().readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/getURL/self-adaption")
    public ResponseEntity<String> getURL(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        return ResponseEntity.ok().body(
                stringRedisTemplate.opsForValue().get(LOGIN_USER_KEY + userId + "self-adaption")
        );
    }

    @GetMapping("/getURL/text-audio")
    public ResponseEntity<List<String>> getURL(@RequestParam(value = "type") Integer type,
                                         HttpServletRequest request) {
        String prefix = switch (type) {
            case 0 -> "text-audio";
            case 1 -> "individuation";
            default -> "";
        };
        String userId = request.getHeader("X-User-Id");
        return ResponseEntity.ok().body(
                stringRedisTemplate.opsForList().range(LOGIN_USER_KEY + userId + ":" + prefix + ":id_counter", 0, -1)
        );
    }

    @PutMapping("/move")
    public ResponseEntity<String> moveOSS(@RequestParam(value = "origin") String originURL,
                                     @RequestParam(value = "targetPath") String targetPath) {
        String targetURL = aliOSSUtils.move(originURL, targetPath);
        return ResponseEntity.ok(targetURL);
    }

    @DeleteMapping("/delete")
    ResponseEntity<?> deleteOSS(@RequestParam(value = "deleteURL") String deleteObjectURL) {
        aliOSSUtils.delete(deleteObjectURL);
        return ResponseEntity.ok().build();
    }

    @Scheduled(cron = "0 0 4 * * ?")
    public void deleteObjects() {
        ObjectListing objectList = aliOSSUtils.getObjectList();
        List<String> collect = objectList.getObjectSummaries().parallelStream()
                .filter(ossObjectSummary -> ossObjectSummary.getLastModified().before(Date.from(LocalDateTime.now().minusDays(1L).atZone(ZoneId.systemDefault()).toInstant())))
                .map(OSSObjectSummary::getKey)
                .toList();
        collect.parallelStream().forEach(collectString -> aliOSSUtils.delete(collectString));
    }
}
