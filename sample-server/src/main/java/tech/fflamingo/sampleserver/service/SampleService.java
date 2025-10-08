package tech.fflamingo.sampleserver.service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.async.DeferredResult;
import tech.fflamingo.common.entity.Sample;

/**
 *
 * @description 样本服务层
 * @author FFlamingO
 * @date 2025-04-02 14:31:07
 * @version 1.0.0
 */
public interface SampleService {

    Sample addSample(String userId, Sample newSample);

    Sample updateSample(String userId, Sample sample);

    DeferredResult<ResponseEntity<?>> getSample(String userId);
}
