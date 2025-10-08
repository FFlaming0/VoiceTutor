package tech.fflamingo.fileserver.utils;


import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.Getter;
import org.springframework.stereotype.Component;

/**
 *
 * @description 阿里云OSSClient单例
 * @author FFlamingO
 * @date 2025-03-31 16:31:34
 * @version 1.0.0
 */
@Component
public class OSSClientSingleton {

    @Resource
    private AliOSSProperty aliOSSProperty;

    private OSS ossClient;
    @Getter
    private OSSEntity ossEntity;

    @PostConstruct
    public void initOSSClient() {
        ClientBuilderConfiguration conf = new ClientBuilderConfiguration();
        conf.setMaxConnections(200);      // 提高最大连接数
        conf.setConnectionTimeout(5000);  // 连接超时时间
        conf.setSocketTimeout(50000);     // 数据读写超时
        ossClient = new OSSClientBuilder().build(aliOSSProperty.getEndpoint(), aliOSSProperty.getAccessKeyId(), aliOSSProperty.getAccessKeySecret(), conf);
        ossEntity = new OSSEntity(aliOSSProperty.getBucketName(), ossClient, aliOSSProperty.getEndpoint());
    }

    @PreDestroy
    protected void shutdownOSSClient() {
        ossClient.shutdown();
    }
}
