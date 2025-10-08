package tech.fflamingo.fileserver;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import tech.fflamingo.fileserver.utils.OSSClientSingleton;
import tech.fflamingo.fileserver.utils.OSSEntity;

@SpringBootTest
class FileServerApplicationTests {

    @Resource
    OSSClientSingleton ossClientSingleton;

    @Test
    void contextLoads() {
    }

    @Test
    void testOSSEntity() {
        OSSEntity ossEntity = ossClientSingleton.getOssEntity();
        System.out.println(ossEntity);
    }

}
