package com.example.usermanagement.util;

import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class AudioValidatorPhoneFormatTest {

    private static final String TEST_AUDIO_DIR = "/Users/xinfazhang/test/audio";

    // ==================== 允许的扩展名测试 ====================

    @Test
    void isValidPhoneAudio_Mp3Extension_ReturnsFalse() throws IOException {
        // MP3 扩展名不在手机录音白名单中
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "龙婉0.mp3"));
        MultipartFile file = new MockMultipartFile("file", "voice.mp3", "audio/mpeg", audioBytes);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "voice.mp3"));
    }

    @Test
    void isValidPhoneAudio_UnsupportedExtension_ReturnsFalse() {
        // WAV 不在手机录音白名单中
        MultipartFile file = new MockMultipartFile("file", "voice.wav", "audio/wav", new byte[1024]);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "voice.wav"));
    }

    @Test
    void isValidPhoneAudio_EmptyExtension_ReturnsFalse() {
        MultipartFile file = new MockMultipartFile("file", "voice", "audio/mpeg", new byte[1024]);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "voice"));
    }

    @Test
    void isValidPhoneAudio_NullFilename_ReturnsFalse() {
        MultipartFile file = new MockMultipartFile("file", "", "audio/mpeg", new byte[1024]);
        assertFalse(AudioValidator.isValidPhoneAudio(file, null));
    }

    // ==================== M4A 真实文件测试 ====================

    @Test
    void isValidPhoneAudio_M4a_001025_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "001025c93a8e401d93997e9586ec977f.m4a"));
        MultipartFile file = new MockMultipartFile("file", "001025c93a8e401d93997e9586ec977f.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioValidator.isValidPhoneAudio(file, "001025c93a8e401d93997e9586ec977f.m4a"), "M4A 时长 2.7s，应该通过");
    }

    @Test
    void isValidPhoneAudio_M4a_0016e8_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "0016e832536244399c7e9cc72993a523.m4a"));
        MultipartFile file = new MockMultipartFile("file", "0016e832536244399c7e9cc72993a523.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioValidator.isValidPhoneAudio(file, "0016e832536244399c7e9cc72993a523.m4a"), "M4A 时长 3.3s，应该通过");
    }

    @Test
    void isValidPhoneAudio_M4a_0056baf_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "0056baf8698c4b69b7d88459814bf8e0.m4a"));
        MultipartFile file = new MockMultipartFile("file", "0056baf8698c4b69b7d88459814bf8e0.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioValidator.isValidPhoneAudio(file, "0056baf8698c4b69b7d88459814bf8e0.m4a"), "M4A 时长 4.4s，应该通过");
    }

    @Test
    void isValidPhoneAudio_M4a_0056ef2b_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "0056ef2b76c2403b958b90bff32b2a87.m4a"));
        MultipartFile file = new MockMultipartFile("file", "0056ef2b76c2403b958b90bff32b2a87.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioValidator.isValidPhoneAudio(file, "0056ef2b76c2403b958b90bff32b2a87.m4a"), "M4A 时长 2.9s，应该通过");
    }

    @Test
    void isValidPhoneAudio_SilkExtension_ReturnsFalse_NoAudioStream() {
        // Silk 格式需要实际的文件内容，仅扩展名无法通过 ffprobe 检测
        MultipartFile file = new MockMultipartFile("file", "voice.silk", "audio/silk", new byte[1024]);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "voice.silk"));
    }

    @Test
    void isValidPhoneAudio_3gppExtension_ReturnsFalse_NoAudioStream() {
        // 3GPP 是 Android 常用语音格式
        MultipartFile file = new MockMultipartFile("file", "voice.3gpp", "audio/3gpp", new byte[1024]);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "voice.3gpp"));
    }

    // ==================== 边界条件测试 ====================

    @Test
    void isValidPhoneAudio_EmptyFile_ReturnsFalse() {
        MultipartFile file = new MockMultipartFile("file", "voice.m4a", "audio/mp4", new byte[0]);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "voice.m4a"));
    }

    @Test
    void isValidPhoneAudio_FileTooLarge_ReturnsFalse() {
        MultipartFile file = new MockMultipartFile("file", "voice.m4a", "audio/mp4", new byte[3 * 1024 * 1024]);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "voice.m4a"));
    }

    @Test
    void isValidPhoneAudio_VideoFile_ReturnsFalse() throws IOException {
        byte[] videoBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "AnimateDiff_00001_ipcoy_1757131091.mp4"));
        MultipartFile file = new MockMultipartFile("file", "video.mp4", "video/mp4", videoBytes);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "video.mp4"));
    }

    @Test
    void isValidPhoneAudio_ImageFile_ReturnsFalse() throws IOException {
        byte[] imageBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-06-19_153249_337.png"));
        MultipartFile file = new MockMultipartFile("file", "image.png", "image/png", imageBytes);
        assertFalse(AudioValidator.isValidPhoneAudio(file, "image.png"));
    }

    @Test
    void isValidPhoneAudio_CaseInsensitiveExtension_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "001025c93a8e401d93997e9586ec977f.m4a"));
        // 大写扩展名也应该被接受
        MultipartFile file = new MockMultipartFile("file", "voice.M4A", "audio/mp4", audioBytes);
        assertTrue(AudioValidator.isValidPhoneAudio(file, "voice.M4A"));
    }

    @Test
    void isValidPhoneAudio_ExtensionWithPath_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "001025c93a8e401d93997e9586ec977f.m4a"));
        // 带路径的文件名
        MultipartFile file = new MockMultipartFile("file", "voice.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioValidator.isValidPhoneAudio(file, "/path/to/recording.m4a"));
    }
}
