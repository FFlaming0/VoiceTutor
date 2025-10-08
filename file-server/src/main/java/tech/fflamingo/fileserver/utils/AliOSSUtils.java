package tech.fflamingo.fileserver.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.alibaba.nacos.common.http.HttpUtils.buildUrl;
import static tech.fflamingo.common.Constant.PathConstant.TEMP;

/**
 *
 * @description 阿里云OSS文件云托管工具类
 * @author FFlamingO
 * @date 2025-03-31 14:56:16
 * @version 1.0.0
 */
@Component
public class AliOSSUtils {

    @Resource
    private OSSClientSingleton ossClientSingleton;

    private static final String URL_PREFIX = "https://fuchuang-fflamingo.";

    /**
     *
     * @description 文件上传倒OSS
     * @author FFlamingO
     * @date 2025-03-31 17:31:48
     * @param file 文件
     * @param path 上传路径
     * @param filename 文件名
     * @return 文件的可访问URL
     * @throws IOException
     */
//    public String upload(MultipartFile file, String path, String filename) throws IOException {
//        InputStream inputStream = file.getInputStream();
//        OSSEntity ossEntity = ossClientSingleton.getOssEntity();
//        ossEntity.getOssClient().putObject(ossEntity.getBucketName(), (path + filename), inputStream);
//
//        return URL_PREFIX + ossEntity.getEndPoint() + "/" + path + filename;
//    }
    public String upload(MultipartFile file, String path, String filename) throws IOException {
        OSSEntity ossEntity = ossClientSingleton.getOssEntity();
        String objectKey = path + filename;
        long fileSize = file.getSize();

        // 根据文件大小选择上传方式（阈值设为100MB）
        if (fileSize > 1024 * 1024) {
            return multipartUpload(file, objectKey, ossEntity);
        } else {
            // 小文件直接上传
            try (InputStream inputStream = file.getInputStream()) {
                ossEntity.getOssClient().putObject(ossEntity.getBucketName(), objectKey, inputStream);
            }
            return buildUrl(ossEntity.getEndPoint(), objectKey);
        }
    }
    public String upload(InputStream inputStream, String path, String filename) {
        OSSEntity ossEntity = ossClientSingleton.getOssEntity();
        ossEntity.getOssClient().putObject(ossEntity.getBucketName(), (path + filename), inputStream);
        return URL_PREFIX + ossEntity.getEndPoint() + "/" + path + filename;
    }

    private String multipartUpload(MultipartFile file, String objectKey, OSSEntity ossEntity) throws IOException {
        // 将MultipartFile转为临时文件
        File tempFile = File.createTempFile("oss-", ".tmp");
        file.transferTo(tempFile);
        tempFile.deleteOnExit(); // 程序退出时删除

        // 初始化分片上传
        InitiateMultipartUploadRequest initRequest = new InitiateMultipartUploadRequest(ossEntity.getBucketName(), objectKey);
        InitiateMultipartUploadResult initResult = ossEntity.getOssClient().initiateMultipartUpload(initRequest);
        String uploadId = initResult.getUploadId();

        // 分片配置（1MB每片）
        long partSize = 1024 * 1024;
        long fileLength = tempFile.length();
        int partCount = (int) (fileLength / partSize);
        if (fileLength % partSize != 0) partCount++;

        // 并行上传分片
        ExecutorService executor = Executors.newFixedThreadPool(20); // 根据带宽调整线程数
        List<PartETag> partETags = Collections.synchronizedList(new ArrayList<>());

        try (FileInputStream fis = new FileInputStream(tempFile)) {
            for (int i = 0; i < partCount; i++) {
                final int partNumber = i + 1;
                long startPos = i * partSize;
                long curPartSize = Math.min(partSize, fileLength - startPos);
                byte[] partBytes = new byte[(int) curPartSize];
                fis.read(partBytes); // 读取当前分片数据

                executor.submit(() -> {
//                    System.out.println("新建分片上传");
                    try (InputStream partStream = new ByteArrayInputStream(partBytes)) {
                        UploadPartRequest uploadPartRequest = new UploadPartRequest();
                        uploadPartRequest.setBucketName(ossEntity.getBucketName());
                        uploadPartRequest.setKey(objectKey);
                        uploadPartRequest.setUploadId(uploadId);
                        uploadPartRequest.setPartNumber(partNumber);
                        uploadPartRequest.setPartSize(curPartSize);
                        uploadPartRequest.setInputStream(partStream);
                        UploadPartResult result = ossEntity.getOssClient().uploadPart(uploadPartRequest);
                        partETags.add(result.getPartETag());
                    } catch (Exception e) {
                        throw new RuntimeException("分片上传失败", e);
                    }
//                    System.out.println("分片上传完成");
                });
            }
        } finally {
            executor.shutdown();
            try {
                executor.awaitTermination(1, TimeUnit.HOURS);
                System.out.println("上传完成");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            tempFile.delete();
        }

        // 按PartNumber排序并完成上传
        partETags.sort(Comparator.comparingInt(PartETag::getPartNumber));
        CompleteMultipartUploadRequest completeRequest = new CompleteMultipartUploadRequest(
                ossEntity.getBucketName(), objectKey, uploadId, partETags);
        ossEntity.getOssClient().completeMultipartUpload(completeRequest);

        return buildUrl(ossEntity.getEndPoint(), objectKey);
    }
    private String buildUrl(String endpoint, String objectKey) {
        return URL_PREFIX + endpoint + "/" + objectKey;
    }


    /**
     * @param objectURL 文件的URL
     * @return 下载的文件数据流
     * @description 下载文件
     * @author FFlamingO
     * @date 2025-04-02 16:33:28
     */
    public OSSObject download(String objectURL) {
        OSSEntity ossEntity = ossClientSingleton.getOssEntity();
        try {
            OSSObject object = ossEntity.getOssClient().getObject(ossEntity.getBucketName(), getObjectKey(objectURL));
            return object;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * @description 删除指定OSS对象文件
     * @author FFlamingO
     * @date 2025-03-31 17:31:23
     * @param url 指定资源URL
     */
    public void delete(String url) {
        OSSEntity ossEntity = ossClientSingleton.getOssEntity();
        ossEntity.getOssClient().deleteObject(ossEntity.getBucketName(), getObjectKey(url));
    }

    /**
     *
     * @description 移动OSS中存储的文件
     * @author FFlamingO
     * @date 2025-03-31 17:30:54
     * @param origin 原文件URL
     * @param endPath 目标目录
     * @return 移动后的文件URL
     */
    public String move(String origin, String endPath) {
        String originKey = getObjectKey(origin);
        String objectName = originKey.split("/")[1];
        OSSEntity ossEntity = ossClientSingleton.getOssEntity();
        String bucketName = ossEntity.getBucketName();
        OSS ossClient = ossEntity.getOssClient();
        ossClient.copyObject(
                bucketName, originKey, bucketName,
                endPath + objectName
        );
//        ossClient.deleteObject(bucketName, originKey);
        return URL_PREFIX + ossEntity.getEndPoint() + "/" + endPath + objectName;
    }

    /**
     *
     * @description 获取OSS中存储的对象列表
     * @author FFlamingO
     * @date 2025-04-01 8:52:53
     * @return List&lt;OSSObjectSummary&gt;
     */
    public ObjectListing getObjectList() {
        OSSEntity ossEntity = ossClientSingleton.getOssEntity();
        return ossEntity.getOssClient().listObjects(ossEntity.getBucketName(), TEMP);
    }

    /**
     *
     * @description 将URL截取为OSS的对象键
     * @author FFlamingO
     * @date 2025-03-31 17:29:55
     * @param url OSS对象的访问URL
     * @return 对象键
     */
    private static String getObjectKey(String url) {
        int slash = url.indexOf('/');
        if (slash == -1) return "";

        slash = url.indexOf('/', slash + 1);
        if (slash == -1) return "";

        slash = url.indexOf('/', slash + 1);
        if (slash == -1) return "";

        return url.substring(slash + 1);

    }

}
