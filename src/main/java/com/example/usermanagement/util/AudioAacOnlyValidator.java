package com.example.usermanagement.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

public class AudioAacOnlyValidator {

    private static final Logger log = LoggerFactory.getLogger(AudioAacOnlyValidator.class);
    private static final int MAX_DURATION_SEC = 60;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    /**
     * 只允许 AAC 编码的音频
     * 拒绝 MP3/WAV/视频/图片/其他
     */
    public static boolean isOnlyValidAac(MultipartFile file) {
        long startTime = System.currentTimeMillis();
        // 1. 文件大小校验
        if (file.isEmpty() || file.getSize() > MAX_FILE_SIZE) {
            return false;
        }

        File tempFile = null;
        try {
            tempFile = Files.createTempFile("audio_aac_", ".tmp").toFile();
            file.transferTo(tempFile);

            // 2. ffprobe 一次获取所有流信息（不限定 a:0，以此同时检测视频流）
            ProcessBuilder pb = new ProcessBuilder(
                    "ffprobe",
                    "-v", "error",
                    "-show_entries", "stream=codec_type,codec_name:format=duration",
                    "-of", "default=noprint_wrappers=1",
                    tempFile.getAbsolutePath()
            );
            pb.redirectErrorStream(true);

            Process process = pb.start();
            String output = readStream(process.getInputStream());

            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                logCost("ffprobe timeout", startTime);
                return false;
            }
            logCost("ffprobe", startTime);
            if (process.exitValue() != 0 || output.trim().isEmpty()) {
                return false;
            }

            // 3. 检查输出中是否存在视频流和 AAC 编码（不依赖字段顺序）
            String outputStr = output.trim();
            if (outputStr.contains("codec_type=video")) {
                // 存在视频流 → 拒绝（视频文件带 AAC 音轨的典型场景）
                return false;
            }
            if (!outputStr.contains("codec_name=aac")) {
                // 没有任何流是 AAC 编码 → 拒绝（MP3/WAV/其他）
                return false;
            }

            // 4. 提取时长并校验 1~60 秒
            String durationStr = null;
            for (String line : outputStr.split("\n")) {
                if (line.startsWith("duration=")) {
                    durationStr = line.substring("duration=".length());
                    break;
                }
            }
            if (durationStr == null || durationStr.trim().isEmpty()) {
                return false;
            }
            double duration = Double.parseDouble(durationStr.trim());
            return duration > 0 && duration <= MAX_DURATION_SEC;

        } catch (Exception e) {
            return false;
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    private static String readStream(InputStream inputStream) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        }
    }

    private static void logCost(String step, long startTime) {
        long cost = System.currentTimeMillis() - startTime;
        log.info("[AudioAacOnlyValidator] {}: {}ms", step, cost);
    }
}
