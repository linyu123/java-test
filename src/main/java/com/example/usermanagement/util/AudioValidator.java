package com.example.usermanagement.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class AudioValidator {

    private static final Logger log = LoggerFactory.getLogger(AudioValidator.class);
    private static final int MAX_DURATION_SEC = 60;
    private static final long MAX_SIZE = 2 * 1024 * 1024;

    /**
     * 完整校验：音频合法性 + 拦截视频/伪造 + 计算真实时长 + 时长≤60s
     * 使用 FFmpeg 获取真实时长，支持所有常见音频格式（m4a, silk, amr, 3gpp, mp3, wav 等）
     */
    public static boolean isValidAudio(MultipartFile file) {
        long startTime = System.currentTimeMillis();

        // 1. 文件大小校验
        if (file.isEmpty() || file.getSize() > MAX_SIZE) {
            logCost("size check failed", startTime);
            return false;
        }

        // 2. 保存到临时文件，FFmpeg 需要文件路径
        File tempFile = null;
        try {
            tempFile = Files.createTempFile("audio_validate_", ".tmp").toFile();
            file.transferTo(tempFile);

            // 3. 使用 FFmpeg 检测格式和时长
            boolean result = validateWithFFmpeg(tempFile);
            logCost("total validation", startTime);
            return result;

        } catch (Exception e) {
            logCost("exception", startTime);
            return false;
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * 使用 FFmpeg 校验音频文件（一次 ffprobe 调用，同时获取音频流信息和时长）
     */
    private static boolean validateWithFFmpeg(File file) throws IOException {
        long startTime = System.currentTimeMillis();

        // 一次 ffprobe 调用获取：是否有音频流 + 时长
        // -select_streams a:0 选择第一个音频流
        // -show_entries stream=codec_type 获取音频流类型
        // -show_entries format=duration 获取时长
        ProcessBuilder pb = new ProcessBuilder(
                "ffprobe",
                "-v", "error",
                "-select_streams", "a:0",
                "-show_entries", "stream=codec_type:format=duration",
                "-of", "csv=p=0",
                file.getAbsolutePath()
        );
        pb.redirectErrorStream(true);

        try {
            Process process = pb.start();
            String output = readStream(process.getInputStream());
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                logCost("ffprobe timeout", startTime);
                return false;
            }

            logCost("ffprobe", startTime);

            if (process.exitValue() != 0 || output.trim().isEmpty()) {
                // 没有音频流（视频、图片等）
                return false;
            }

            // 解析输出：stream,audio 或 stream,audio\nformat,1.234567
            // 需要从输出中提取 duration
            double duration = parseDurationFromOutput(output);
            if (duration < 0) {
                return false;
            }

            // 时长合法 1~60秒
            return duration > 0 && duration <= MAX_DURATION_SEC;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 从 ffprobe 输出中解析时长
     * 输出格式（csv）：
     *   audio
     *   13.680000
     * 第一行表示有音频流，第二行是 duration
     */
    private static double parseDurationFromOutput(String output) {
        if (output == null || output.trim().isEmpty()) {
            return -1;
        }

        String[] lines = output.trim().split("\n");
        if (lines.length < 2) {
            return -1;
        }

        // 第一行包含音频流信息
        if (!lines[0].contains("audio")) {
            return -1;
        }

        // 第二行是 duration
        try {
            return Double.parseDouble(lines[1].trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * 读取流并返回字符串（保留换行符用于解析）
     */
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
        log.info("[AudioValidator] {}: {}ms", step, cost);
    }

    // ==================== 手机录音格式白名单 ====================
    // iOS: m4a (AAC)
    // Android/微信: silk, amr, 3gpp, m4a
    private static final Set<String> PHONE_AUDIO_EXTENSIONS = Set.of(
            "m4a", "silk", "amr", "3gpp", "3gp"
    );

    /**
     * 校验手机录音格式（只允许手机常见录音格式）
     * 在 isValidAudio 基础上额外检查扩展名白名单
     *
     * @param file 上传的文件
     * @param originalFilename 原始文件名（用于扩展名检测）
     * @return 是否为有效的手机录音格式
     */
    public static boolean isValidPhoneAudio(MultipartFile file, String originalFilename) {
        long startTime = System.currentTimeMillis();

        // 1. 文件大小校验
        if (file.isEmpty() || file.getSize() > MAX_SIZE) {
            logCost("size check failed", startTime);
            return false;
        }

        // 2. 扩展名校验（手机录音格式白名单）
        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!PHONE_AUDIO_EXTENSIONS.contains(extension)) {
            logCost("extension check failed: " + extension, startTime);
            return false;
        }

        // 3. 保存到临时文件，FFmpeg 需要文件路径
        File tempFile = null;
        try {
            tempFile = Files.createTempFile("audio_validate_", ".tmp").toFile();
            file.transferTo(tempFile);

            // 4. 使用 FFmpeg 检测格式和时长
            boolean result = validateWithFFmpeg(tempFile);
            logCost("total validation", startTime);
            return result;

        } catch (Exception e) {
            logCost("exception", startTime);
            return false;
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    private static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDot = filename.lastIndexOf('.');
        if (lastDot < 0) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }
}
