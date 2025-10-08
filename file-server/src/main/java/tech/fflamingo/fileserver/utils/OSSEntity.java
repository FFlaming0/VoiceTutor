package tech.fflamingo.fileserver.utils;

import com.aliyun.oss.OSS;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OSSEntity {
    private String bucketName;
    private OSS ossClient;
    private String endPoint;
}