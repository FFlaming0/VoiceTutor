package tech.fflamingo.sampleserver.controller;


import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;
import tech.fflamingo.common.entity.Sample;
import tech.fflamingo.common.utils.RegexUtils;
import tech.fflamingo.feign.client.FileManageClient;
import tech.fflamingo.sampleserver.mapper.SampleMapper;
import tech.fflamingo.sampleserver.service.SampleService;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import static tech.fflamingo.common.Constant.PathConstant.SAMPLE;

/**
 * 
 * @description 样本接口控制层
 * @author FFlamingO
 * @date 2025-04-02 14:22:25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/work")
public class SampleController {

    @Resource
    private SampleMapper sampleMapper;
    @Resource
    private SampleService sampleService;
    @Resource
    private FileManageClient fileManageClient;
    

    /**
     *
     * @description 查询当前用户所有样本，使用异步处理列表加速
     * @author FFlamingO
     * @date 2025-03-12 16:33:16
     * @return 异步响应结果
     */
    @GetMapping("/samples")
    public DeferredResult<ResponseEntity<?>> samples(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        return sampleService.getSample(userId);
    }

    /**
     *
     * @deprecated 前端自行分类
     * @description 按条件查询当前用户的样本
     * @author FFlamingO
     * @date 2025-03-12 20:29:32
     * @param language 语种tag
     * @param tags 其他tag
     * @return 符合条件的tags
     */
    @Deprecated
    @GetMapping("/samples/type")
    public ResponseEntity<?> samplesWithType(@RequestParam(required = false) List<String> language,
                                             @RequestParam(required = false) List<String> tags,
                                             HttpServletRequest request) {
        if ((language == null || language.isEmpty()) && (tags == null || tags.isEmpty()))
            return ResponseEntity.badRequest().body("条件标签不可为空");

        List<Sample> sampleList = sampleMapper.getSampleWithTags(
                request.getHeader("X-User-Id"), language, tags
        );
        return ResponseEntity.ok().body(sampleList);
    }

    /**
     *
     * @description 新增样本库
     * @author FFlamingO
     * @date 2025-02-05 16:37:34
     * @return 包含上传之后的该用户的所有样本列表
     */
    @PostMapping("/sample")
    public ResponseEntity<?> addSample(@RequestBody Sample newSample, HttpServletRequest request) {
        return getResponseEntity(newSample, (id, sample) -> sampleService.addSample(id, sample), request);
    }

    /**
     *
     * @description 更新样本源
     * @author FFlamingO
     * @date 2025-03-16 17:25:58
     * @param updateSample 更新信息的样本
     * @return 更新后的样本
     */
    @PutMapping("/sample/update")
    public ResponseEntity<?> changeSampleSource(@RequestBody Sample updateSample, HttpServletRequest request) {
        return getResponseEntity(updateSample, (id, sample) -> sampleService.updateSample(id, sample), request);
    }

    /**
     *
     * @description 选择删除样本
     * @author FFlamingO
     * @date 2025-03-18 19:41:02
     * @param sampleId 样本Id
     * @return 删除相关信息
     */
    @DeleteMapping("/sample/delete/{sampleId}")
    public ResponseEntity<?> deleteSample(@PathVariable String sampleId,
                                          HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        ResponseEntity<String> response = fileManageClient.deleteOSS(sampleMapper.getDeleteURLList(sampleId, userId));
        Integer deleteNum = sampleMapper.deleteSample(sampleId, userId);
        return (deleteNum > 0 || response.getStatusCode().value() != 200) ?
                ResponseEntity.ok().body("删除成功") : ResponseEntity.internalServerError().body("服务器异常或样本不存在");
    }

    /**
     *
     * @description 获取结果
     * @author FFlamingO
     * @date 2025-03-16 19:11:30
     * @param sample 样本
     * @param sampleFunction 样本函数
     * @return ResponseEntity<?>
     */
    private ResponseEntity<?> getResponseEntity(@RequestBody Sample sample, BiFunction<String, Sample, Sample> sampleFunction, HttpServletRequest request) {
        Map<Boolean, ?> booleanMap = sampleInspect(sample, sampleFunction, request);
        if (booleanMap.get(false) != null)
            return booleanMap.get(false).equals("") ?
                    ResponseEntity.internalServerError().build() :
                    ResponseEntity.badRequest().body(booleanMap.get(false));
        else
            return ResponseEntity.ok().body(booleanMap.get(true));
    }

    /**
     *
     * @description 样本合法性检验、方法调用、文件移动
     * @author FFlamingO
     * @date 2025-03-16 18:11:22
     * @param sample 样本
     * @param sampleFunction 样本函数
     * @return 结果Map
     */
    private Map<Boolean, ?> sampleInspect(Sample sample,
                                          BiFunction<String, Sample, Sample> sampleFunction,
                                          HttpServletRequest request) {
        String sampleName = sample.getSampleName();
        String sampleRemark = sample.getRemark();

        if (sampleName == null || sampleName.isEmpty())
            return Map.of(false, "样本名不能为空");
        if (sampleRemark.length() > 30 || sampleName.length() > 30)
            return Map.of(false, "样本名或备注超过30字");
        if (RegexUtils.isLanguageTagValid(sample.getLanguage())
                || (sample.getDialect() == null || sample.getDialect().length() > 10)
                || (sample.getTone() == null || sample.getTone().length() > 10)
        )
            return Map.of(false, "标签过长或格式错误");
        if ("样例".equals(sample.getDialect()))
            return Map.of(false, "不允许使用\"样例\"作为标签名");

        String userId = request.getHeader("X-User-Id");
        String originAudioURL = sample.getOriginAudio();

        ResponseEntity<String> response = fileManageClient.moveOSS(originAudioURL, SAMPLE);

        if (response.getStatusCode().value() != 200) {
            System.out.println("文件移动失败");
            return Map.of(false, "");
        }
        sample.setOriginAudio(response.getBody());
        Sample apply = sampleFunction.apply(userId, sample);

        return Map.of(true, apply);
    }
    
}
