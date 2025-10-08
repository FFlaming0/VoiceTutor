package tech.fflamingo.common.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Objects;

import static org.springframework.util.FileCopyUtils.copyToByteArray;

/**
 *
 * @description 图片工具类
 * @author FFlamingO
 * @date 2025-02-08 17:26:29
 * @version 1.0.0
 */
public class PicUtils {
    // TODO 这个类需要修改适应项目

    public static final String AVATAR_ABSOLUTE_PATH = "." + File.separator + "avatar" + File.separator;
    public static final String PICTURE_SUFFIX = ".jpg";


    /**
     *
     * @description 将前端传回MultipartFile类型图片转为base64编码的字符串
     * @author FFlamingO
     * @date 2025-02-08 17:26:40
     * @param image 前端传回的MultipartFile
     * @return base64编码的字符串
     * @throws IOException
     */
    public static String pic2Base64(MultipartFile image) throws IOException {

        // 解析文件后缀 判断文件格式
        String suffix = Objects.requireNonNull(image.getOriginalFilename())
                .substring(image.getOriginalFilename().lastIndexOf("."));
        if (!RegexUtils.isPictureValid(suffix)) {
            return null;
        }

        // 编码
        InputStream inputStream = image.getInputStream();
        byte[] picData = copyToByteArray(inputStream);
        return Base64.getEncoder().encodeToString(picData);
    }

    /**
     *
     * @description 将inputStream用base64编码
     * @author FFlamingO
     * @date 2025-02-08 17:26:56
     * @param inputStream 包含图片的输入流
     * @return base64编码字符串
     * @throws IOException
     */
    public static String pic2Base64(InputStream inputStream) throws IOException {
        byte[] picData = copyToByteArray(inputStream);
        return Base64.getEncoder().encodeToString(picData);
    }

    /**
     *
     * @description 将base64字符串转为图片存储在本地
     * @author FFlamingO
     * @date 2025-02-08 17:27:09
     * @param base64Str base64字符串
     * @param filename 转存的文件名
     * @return 存储文件的相对路径
     */
    public static String base642Pic(String base64Str, String filename) {
        byte[] picData = Base64.getDecoder().decode(base64Str);
        String filePath = AVATAR_ABSOLUTE_PATH + filename + PICTURE_SUFFIX;
        File newPic = new File(filePath);

        // 文件夹不存在时创建
        if (!newPic.getParentFile().exists()) {
            newPic.getParentFile().mkdirs();
        }
        // 文件已存在时提前删除
        if (newPic.exists())
            newPic.delete();

        try (
                FileOutputStream fos = new FileOutputStream(newPic)
                ) {
            fos.write(picData);
        } catch (Exception e) {
            throw new RuntimeException();
        }
        return filePath;
    }
}
