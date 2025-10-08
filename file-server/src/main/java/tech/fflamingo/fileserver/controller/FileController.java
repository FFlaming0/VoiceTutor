package tech.fflamingo.fileserver.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import tech.fflamingo.fileserver.utils.AliOSSUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static tech.fflamingo.common.Constant.PathConstant.AUDIO;
import static tech.fflamingo.common.Constant.PathConstant.TEMP;

/**
 *
 * @description 文件管理控制器
 * @author FFlamingO
 * @date 2025-03-31 15:03:08
 * @version 1.0.0
 */
@RestController
@RequestMapping("/files")
public class FileController {

    /*
     * 初始化临时文件目录
     */
    static {
        File tempPath = new File(TEMP);
        if (!tempPath.exists())
            tempPath.mkdirs();
    }


    @Resource
    private AliOSSUtils aliOSSUtils;
    @Resource
    private ObjectMapper jsonConverter;


    /**
     *
     * @description 上传用户头像
     * @author FFlamingO
     * @date 2025-03-31 15:20:35
     * @param picture 头像文件
     * @param request 请求体
     * @return 响应体 - 包含文件相关信息
     */
    @PostMapping("/upload/avatar")
    public ResponseEntity<String> uploadAvatar(@RequestParam(value = "picture") MultipartFile picture,
                                               HttpServletRequest request) {
        try {
            return uploadPicture(picture, 1024 * 1024, request.getHeader("X-User-Id"));
        } catch (IOException e) {
//            return ResponseEntity.internalServerError().body("文件管理服务器异常");
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * @description 上传数字人模型
     * @author FFlamingO
     * @date 2025-03-31 15:21:20
     * @param model 模型文件
     * @param request 请求体
     * @return 响应体 - 包含文件相关信息
     */
    @PostMapping("/upload/model")
    public ResponseEntity<String> uploadAvatarModel(@RequestParam(value = "model") MultipartFile model,
                                                    HttpServletRequest request) {
        try {
            return uploadPicture(model, 20 * 1024 * 1024, request.getHeader("X-User-Id"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("文件管理服务器异常");
        }
    }

    @PostMapping("/upload/media")
    public ResponseEntity<?> uploadMedia(@RequestParam(value = "file") MultipartFile file,
                                         HttpServletRequest request) throws IOException {
        String userId = request.getHeader("X-User-Id");
        if (file == null || file.isEmpty()){
            return ResponseEntity.badRequest().body("未选择文件");
        }

        String contentType = file.getContentType();
        System.out.println(contentType);
        if (contentType == null ||
                (!contentType.split("/")[0].equals("audio") &&
                        !contentType.split("/")[0].equals("image") &&
                        !contentType.split("/")[0].equals("video") &&
                        !contentType.split("/")[1].equals("vnd.ms-powerpoint") &&
                        !contentType.split("/")[1].equals("vnd.openxmlformats-officedocument.presentationml.presentation"))) {

            return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body("不支持的文件格式");
        }

        String newFileName = userId + String.join("", UUID.randomUUID().toString().split("-"));
        String originFilename = file.getOriginalFilename();
        String extension = originFilename.substring(originFilename.lastIndexOf("."));
        String url = aliOSSUtils.upload(file, TEMP, newFileName + extension);

        Map<String, String> resultMap = file2ResultMap(file);
        if (resultMap.get("size").equals("too large"))
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body("文件过大，文件最大限制为2GB");

        resultMap.put("mediaPath", url);
        System.out.println(resultMap);
        return ResponseEntity.ok().body(resultMap);
    }

    @PostMapping("/upload/result")
    public String uploadResult(@RequestParam(value = "result") MultipartFile result,
                               @RequestParam(value = "path") String path) throws IOException {

//        String url = aliOSSUtils.upload(result, path, result.getOriginalFilename());
//        System.out.println(url);
//        return url;
        return aliOSSUtils.upload(result, path, result.getOriginalFilename());
    }

    /**
     *
     * @description 统一处理图片文件
     * @author FFlamingO
     * @date 2025-03-21 20:59:25
     * @param picture 图片
     * @param sizeLimit 大小限制
     * @param userId 用户Id
     * @return ResponseEntity响应类
     * @throws IOException io异常
     */
    private ResponseEntity<String> uploadPicture(MultipartFile picture, Integer sizeLimit, String userId) throws IOException {
        if (picture == null || picture.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("未选择文件");
        }

        long fileSize = picture.getSize();
        String contentType = picture.getContentType();
        if (contentType == null || !contentType.split("/")[0].equals("image")) {
            return new ResponseEntity<>(
                    "不支持的图片格式",
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE
            );
        }
        if (fileSize > sizeLimit) {
            return new ResponseEntity<>(
                    "文件过大，图片最大限制为" + sizeLimit / Math.pow(1024, 2) + "MB",
                    HttpStatus.PAYLOAD_TOO_LARGE
            );
        }

        String newFilename = userId + String.join("", UUID.randomUUID().toString().split("-"))
                + picture.getOriginalFilename().substring(picture.getOriginalFilename().lastIndexOf("."));
        String url = aliOSSUtils.upload(picture, TEMP, newFilename);

        Map<String, String> resultMap = avatar2ResultMap(picture, sizeLimit);
        if (resultMap.get("size").equals("too large"))
            return new ResponseEntity<>(
                    "文件过大，图片最大限制为" + sizeLimit / Math.pow(1024, 2) + "MB",
                    HttpStatus.PAYLOAD_TOO_LARGE
            );
        resultMap.put("filePath", url);

        return ResponseEntity.ok().body(jsonConverter.writeValueAsString(resultMap));
    }

    /**
     *
     * @description 返回包含avatar基础信息的Map
     * @author FFlamingO
     * @date 2025-02-08 15:44:28
     * @param file 文件-MultipartFile对象
     * @return Map: {"fileName": xxx, "size: xxxMB"}
     */
    private static Map<String, String> avatar2ResultMap(MultipartFile file, Integer maxSize) {
        DecimalFormat df = new DecimalFormat("#.00");
        String originalFilename = file.getOriginalFilename();
        long fileSize = file.getSize();
        String fileSize_ = "0B";
        if (fileSize < 1024) fileSize_ = df.format(fileSize) + "B";
        else if (fileSize < Math.pow(1024, 2)) fileSize_ = df.format(fileSize / 1024) + "KB";
        else if (fileSize < maxSize) fileSize_ = df.format(fileSize / Math.pow(1024, 2)) + "MB";
        else return new HashMap<>(Map.of("size", "too large"));

        return new HashMap<>(Map.of(
                "fileName", originalFilename,
                "size", fileSize_
        ));
    }

    /**
     *
     * @description 返回包含file基础信息的Map
     * @author FFlamingO
     * @date 2025-02-08 15:44:28
     * @param file 文件-MultipartFile对象
     * @return Map: {"fileName": xxx, "size: xxxMB"}
     */
    private static Map<String, String> file2ResultMap(MultipartFile file) {
        DecimalFormat df = new DecimalFormat("#.00");
        String originalFilename = file.getOriginalFilename();
        long fileSize = file.getSize();
        String fileSize_ = "0B";
        if (fileSize < 1024) fileSize_ = df.format(fileSize) + "B";
        else if (fileSize < Math.pow(1024, 2)) fileSize_ = df.format(fileSize / 1024) + "KB";
        else if (fileSize < Math.pow(1024, 3)) fileSize_ = df.format(fileSize / Math.pow(1024, 2)) + "MB";
            // 最高不超过2GB
        else if (fileSize < Math.pow(1024, 3) * 2) fileSize_ = df.format(fileSize / Math.pow(1024, 3)) + "GB";
        else return new HashMap<>(Map.of("size", "too large"));

        return new HashMap<>(Map.of(
                "fileName", originalFilename,
                "size", fileSize_
        ));
    }

}
