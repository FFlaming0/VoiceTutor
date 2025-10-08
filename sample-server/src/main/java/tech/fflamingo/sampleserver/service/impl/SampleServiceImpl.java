package tech.fflamingo.sampleserver.service.impl;

import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.async.DeferredResult;
import tech.fflamingo.common.entity.Sample;
import tech.fflamingo.sampleserver.mapper.SampleMapper;
import tech.fflamingo.sampleserver.service.SampleService;
import tech.fflamingo.sampleserver.utils.MlUtils;

import java.io.IOException;
import java.text.Collator;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

@Service
public class SampleServiceImpl implements SampleService {

    private static final ThreadLocal<Collator> CHINA_COLLATOR = ThreadLocal.withInitial(
            () -> Collator.getInstance(Locale.CHINA)
    );

    @Resource
    private SampleMapper sampleMapper;
    @Resource(name = "sampleHandler")
    private Executor sampleExecutor;
    @Resource
    private MlUtils mlUtils;


    @Override
    public DeferredResult<ResponseEntity<?>> getSample(String userId) {
        List<Sample> sampleList = sampleMapper.getSampleList(userId);
        List<Sample> standardSampleList = sampleMapper.getStandardSampleList();
        sampleList.addAll(standardSampleList);

        // tag 不为空并排序
        CompletableFuture<Set<String>> languagesFuture = CompletableFuture.supplyAsync(() ->
                        sampleList.stream()
                                .map(Sample::getLanguage)
                                .filter(s -> !(s == null || s.isEmpty()))
                                .collect(Collectors.toCollection(
                                        () -> new TreeSet<>(CHINA_COLLATOR.get())
                                )),
                sampleExecutor
        );

        CompletableFuture<Set<String>> dialectsFuture = CompletableFuture.supplyAsync(() -> {
                    Set<String> finalSet = new LinkedHashSet<>();
                    finalSet.add("普通话");
                    finalSet.addAll(
                            sampleList.stream()
                                    .map(Sample::getDialect)
                                    .filter(s -> !(s == null || s.isEmpty()))
                                    .collect(Collectors.toCollection(
                                            () -> new TreeSet<>(CHINA_COLLATOR.get())
                                    )));
                    return finalSet;
                },
                sampleExecutor
        );

        CompletableFuture<Set<String>> tonesFuture = CompletableFuture.supplyAsync(() ->
                        sampleList.stream()
                                .map(Sample::getTone)
                                .filter(s -> !(s == null || s.isEmpty()))
                                .collect(Collectors.toCollection(
                                        () -> new TreeSet<>(CHINA_COLLATOR.get())
                                )),
                sampleExecutor
        );

        CompletableFuture<Set<String>> gendersFuture = CompletableFuture.supplyAsync(() ->
                        sampleList.stream()
                                .map(Sample::getGender)
                                .filter(s -> !(s == null || s.isEmpty()))
                                .collect(Collectors.toCollection(
                                        () -> new TreeSet<>(CHINA_COLLATOR.get())
                                )),
                sampleExecutor
        );

        DeferredResult<ResponseEntity<?>> deferredResult = new DeferredResult<>();

        // 非阻塞式异步处理
        CompletableFuture.allOf(languagesFuture, dialectsFuture, tonesFuture, gendersFuture).whenComplete((result, throwable) -> {
            if (throwable != null) {
                deferredResult.setErrorResult(ResponseEntity.internalServerError().body("多线程处理异常" + throwable));
                System.out.println("出错1");
                return;
            }
            try {
                LinkedHashMap<String, Object> resultMap = new LinkedHashMap<>();
                resultMap.put("languages", languagesFuture.get());
                resultMap.put("dialects", dialectsFuture.get());
                resultMap.put("tones", tonesFuture.get());
                resultMap.put("genders", gendersFuture.get());
                resultMap.put("sampleList", sampleList);
                deferredResult.setResult(
                        ResponseEntity.ok().body(resultMap)
                );
            } catch (Exception e) {
                deferredResult.setErrorResult(ResponseEntity.internalServerError().body("多线程处理异常" + throwable));
                System.out.println("出错2");
                throw new RuntimeException(e);
            }
        });

        return deferredResult;
    }

    @Override
    public Sample addSample(String userId, Sample newSample) {
        newSample.setTime(LocalDateTime.now());
        newSample.setSampleId(String.join("", UUID.randomUUID().toString().split("-")));
        newSample.setUserId(userId);
        newSample.setTxt(" ");

        try {
            String sampleText = mlUtils.getSampleText(newSample.getOriginAudio());
            newSample.setTxt(sampleText);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        sampleMapper.insert(newSample);
        return newSample;
    }

    @Override
    public Sample updateSample(String userId, Sample sample) {
        sample.setUserId(userId);
        try {
            String sampleText = mlUtils.getSampleText(sample.getOriginAudio());
            sample.setTxt(sampleText);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        sampleMapper.update(sample);
        return sample;
    }
}
