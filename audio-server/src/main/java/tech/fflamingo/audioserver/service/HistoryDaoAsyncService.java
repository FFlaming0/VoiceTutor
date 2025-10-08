package tech.fflamingo.audioserver.service;


import java.nio.file.Path;

public interface HistoryDaoAsyncService {

    void processMediaAsync(Path resultPath, String media, Path storePath, Integer type, String sampleId, String fileName, String userId);

    void newTextAudioHistory(String tempFile, String userId, String sampleId, String text, String speed, String tone,
                             String sampleURL, String sampleTxt, String authorization, String type);
}
