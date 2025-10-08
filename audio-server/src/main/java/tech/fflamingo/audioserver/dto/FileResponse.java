package tech.fflamingo.audioserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;

/**
 *
 * @description 文件响应类
 * @author FFlamingO
 * @date 2025-04-04 14:10:15
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileResponse {
    private Flux<DataBuffer> fileStream;
//    private InputStreamResource fileStream;
    private String filename;
//    private String contentDisposition;

    public static InputStream convert(Flux<DataBuffer> fileStream) {
        PipedOutputStream pos = new PipedOutputStream();
        PipedInputStream pis = null; // 设置合适的缓冲区大小
        try {
            pis = new PipedInputStream(pos, 1024 * 1024);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        DataBufferUtils.write(fileStream, pos)
                .subscribeOn(Schedulers.boundedElastic()) // 在弹性线程池中执行
                .doOnTerminate(() -> {
                    try {
                        pos.close(); // 完成或出错时关闭输出流
                    } catch (IOException ignored) {
                    }
                })
                .subscribe(
                        DataBufferUtils.releaseConsumer(), // 释放每个DataBuffer
                        error -> {
                            try {
                                pos.close(); // 发生错误时关闭流
                            } catch (IOException ignored) {
                            }
                        }
                );

        return pis;
    }
}