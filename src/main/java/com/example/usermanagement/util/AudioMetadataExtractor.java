package com.example.usermanagement.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

/**
 * 提取音频文件的元数据（codec_type, codec_name, duration），不做业务判断，由上游决定。
 */
public class AudioMetadataExtractor {

    private static final Logger log = LoggerFactory.getLogger(AudioMetadataExtractor.class);
    private static final int FFPROBE_TIMEOUT_SEC = 10;

    // ---- 识别结果码 ----
    public static final int CODE_SUCCESS = 0;
    public static final int CODE_EMPTY_FILE = 1;
    public static final int CODE_TIMEOUT = 2;
    public static final int CODE_NO_AUDIO_STREAM = 3;
    public static final int CODE_ERROR = 4;

    /**
     * 识别结果，code 取值为 CODE_SUCCESS / CODE_EMPTY_FILE / CODE_TIMEOUT / CODE_NO_AUDIO_STREAM / CODE_ERROR。
     */
    public record AudioMetadataResult(AudioMetadata metadata, Integer code, String message) {
    }

    public record AudioMetadata(String codecType, String codecName, String duration) {
        public double getDurationSeconds() {
            try {
                return duration != null && !duration.isEmpty() ? Double.parseDouble(duration) : -1;
            } catch (NumberFormatException e) {
                return -1;
            }
        }
    }

    public static AudioMetadataResult extract(MultipartFile file) {
        File tempFile = null;
        try {
            if (file.isEmpty()) {
                return new AudioMetadataResult(null, CODE_EMPTY_FILE, "file is empty");
            }

            tempFile = Files.createTempFile("audio_meta_", ".tmp").toFile();
            file.transferTo(tempFile);

            long start = System.currentTimeMillis();

            Process process = new ProcessBuilder(
                    "ffprobe",
                    "-v", "error",
                    "-show_entries", "stream=codec_type,codec_name:format=duration",
                    "-of", "default=noprint_wrappers=1",
                    tempFile.getAbsolutePath()
            ).redirectErrorStream(true).start();

            boolean finished;
            try {
                finished = process.waitFor(FFPROBE_TIMEOUT_SEC, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                process.destroyForcibly();
                return new AudioMetadataResult(null, CODE_ERROR, "interrupted");
            }
            if (!finished) {
                process.destroyForcibly();
                log.warn("ffprobe timeout, cost={}ms", System.currentTimeMillis() - start);
                return new AudioMetadataResult(null, CODE_TIMEOUT, "ffprobe timeout");
            }

            String output = readStream(process.getInputStream());
            if (process.exitValue() != 0 || output.trim().isEmpty()) {
                return new AudioMetadataResult(null, CODE_NO_AUDIO_STREAM, "no audio stream");
            }

            log.info("ffprobe cost={}ms", System.currentTimeMillis() - start);
            AudioMetadata meta = parseMetadata(output);
            return new AudioMetadataResult(meta, CODE_SUCCESS, "ok");

        } catch (Exception e) {
            log.warn("extract audio metadata failed: {}", e.getMessage());
            return new AudioMetadataResult(null, CODE_ERROR, e.getMessage());
        } finally {
            if (tempFile != null && tempFile.exists()) {
                try {
                    Files.delete(tempFile.toPath());
                } catch (IOException e) {
                    log.debug("failed to delete temp file: {}", e.getMessage());
                }
            }
        }
    }

    private static AudioMetadata parseMetadata(String output) {
        StringBuilder codecTypes = new StringBuilder();
        StringBuilder codecNames = new StringBuilder();
        String durationStr = null;

        for (String line : output.trim().split("\n")) {
            if (line.startsWith("codec_type=")) {
                String type = extractValue(line);
                if (type != null) {
                    if (!codecTypes.isEmpty()) {
                        codecTypes.append("/");
                    }
                    codecTypes.append(type);
                }
            } else if (line.startsWith("codec_name=")) {
                String name = extractValue(line);
                if (name != null) {
                    if (!codecNames.isEmpty()) {
                        codecNames.append("/");
                    }
                    codecNames.append(name);
                }
            } else if (line.startsWith("duration=")) {
                durationStr = extractValue(line);
            }
        }

        String codecType = !codecTypes.isEmpty() ? codecTypes.toString() : null;
        String codecName = !codecNames.isEmpty() ? codecNames.toString() : null;
        return new AudioMetadata(codecType, codecName, durationStr);
    }

    private static String extractValue(String line) {
        int idx = line.indexOf('=');
        return idx >= 0 && idx < line.length() - 1 ? line.substring(idx + 1).trim() : null;
    }

    private static String readStream(java.io.InputStream inputStream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }
}
