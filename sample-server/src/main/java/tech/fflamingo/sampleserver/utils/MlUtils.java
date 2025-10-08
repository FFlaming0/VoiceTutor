package tech.fflamingo.sampleserver.utils;

import jakarta.annotation.Resource;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import tech.fflamingo.feign.client.FileManageClient;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 *
 * @description 生成样本对应的文本
 * @author FFlamingO
 * @date 2025-04-05 16:40:03
 * @version 1.0.0
 */
@Component
public class MlUtils {

    @Resource
    private FileManageClient fileManageClient;


    /**
     *
     * @description 获取样本音频的文本
     * @author FFlamingO
     * @date 2025-04-05 17:00:25
     * @param sampleURL 样本URL
     * @return 样本音频的文件
     * @throws IOException
     */
    public String getSampleText(String sampleURL) throws IOException {
        String requestURL = "http://192.168.6.226:8225/sample_asr";
        // 1. 从sampleURL下载音频文件
        ResponseEntity<byte[]> download = fileManageClient.download(sampleURL);
        if (download.getStatusCode().value() != 200)
            return null;

        // 2. 创建并配置POST请求到requestURL
        HttpPost httpPost = new HttpPost(requestURL);
        httpPost.setHeader("Content-Type", "application/octet-stream"); // 根据实际音频类型调整
        ByteArrayEntity entity = new ByteArrayEntity(download.getBody(), ContentType.parse("audio/mpeg"));
        httpPost.setEntity(entity);

        // 3. 发送请求并获取响应
        try (CloseableHttpClient httpClient = HttpClientBuilder.create().build();
             CloseableHttpResponse response = httpClient.execute(httpPost)
        ) {
            // 4. 处理文本响应（假设返回文本）
            return new String(EntityUtils.toByteArray(response.getEntity()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("请求处理失败", e);
        }
    }
}
