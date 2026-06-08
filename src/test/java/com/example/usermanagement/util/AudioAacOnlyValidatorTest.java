package com.example.usermanagement.util;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AudioAacOnlyValidatorTest {

    private static final String TEST_AUDIO_DIR = "/Users/xinfazhang/test/audio";

    // ==================== AAC 编码测试（应该通过） ====================

    @Test
    void isOnlyValidAac_M4a_001025_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "001025c93a8e401d93997e9586ec977f.m4a"));
        MultipartFile file = new MockMultipartFile("file", "001025c93a8e401d93997e9586ec977f.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioAacOnlyValidator.isOnlyValidAac(file), "M4A 时长 2.7s，应该通过");
    }

    @Test
    void isOnlyValidAac_M4a_0016e8_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "0016e832536244399c7e9cc72993a523.m4a"));
        MultipartFile file = new MockMultipartFile("file", "0016e832536244399c7e9cc72993a523.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioAacOnlyValidator.isOnlyValidAac(file), "M4A 时长 3.3s，应该通过");
    }

    @Test
    void isOnlyValidAac_M4a_0056baf_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "0056baf8698c4b69b7d88459814bf8e0.m4a"));
        MultipartFile file = new MockMultipartFile("file", "0056baf8698c4b69b7d88459814bf8e0.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioAacOnlyValidator.isOnlyValidAac(file), "M4A 时长 4.4s，应该通过");
    }

    @Test
    void isOnlyValidAac_M4a_0056ef2b_ReturnsTrue() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "0056ef2b76c2403b958b90bff32b2a87.m4a"));
        MultipartFile file = new MockMultipartFile("file", "0056ef2b76c2403b958b90bff32b2a87.m4a", "audio/mp4", audioBytes);
        assertTrue(AudioAacOnlyValidator.isOnlyValidAac(file), "M4A 时长 2.9s，应该通过");
    }

    // ==================== 非 AAC 编码测试（应该拒绝） ====================

    @Test
    void isOnlyValidAac_Mp3Format_ReturnsFalse() throws IOException {
        // MP3 编码不是 AAC，应该被拒绝
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "龙婉0.mp3"));
        MultipartFile file = new MockMultipartFile("file", "龙婉0.mp3", "audio/mpeg", audioBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "MP3 编码不是 AAC，应该拒绝");
    }

    @Test
    void isOnlyValidAac_Mp3_龙婉1_ReturnsFalse() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "龙婉1.mp3"));
        MultipartFile file = new MockMultipartFile("file", "龙婉1.mp3", "audio/mpeg", audioBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "MP3 编码不是 AAC，应该拒绝");
    }

    @Test
    void isOnlyValidAac_Mp3_龙婉2_ReturnsFalse() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "龙婉2.mp3"));
        MultipartFile file = new MockMultipartFile("file", "龙婉2.mp3", "audio/mpeg", audioBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "MP3 编码不是 AAC，应该拒绝");
    }

    // ==================== 非音频文件测试（应该拒绝） ====================

    @Test
    void isOnlyValidAac_VideoFile_ReturnsFalse() throws IOException {
        byte[] videoBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "AnimateDiff_00001_ipcoy_1757131091.mp4"));
        MultipartFile file = new MockMultipartFile("file", "video.mp4", "video/mp4", videoBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "视频文件应被拒绝");
    }

    @Test
    void isOnlyValidAac_VideoFile_jjyin_ReturnsFalse() throws IOException {
        byte[] videoBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "AnimateDiff_00001_jjyin_1754271805.mp4"));
        MultipartFile file = new MockMultipartFile("file", "video.mp4", "video/mp4", videoBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "视频文件应被拒绝");
    }

    @Test
    void isOnlyValidAac_VideoFile_p82_ReturnsFalse() throws IOException {
        byte[] videoBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "4c927d26011ee42b463cffc4dd18e4d5.mp4"));
        MultipartFile file = new MockMultipartFile("file", "video.mp4", "video/mp4", videoBytes);
        boolean onlyValidAac = AudioAacOnlyValidator.isOnlyValidAac(file);
        assertFalse(onlyValidAac, "视频文件应被拒绝");
    }

    @Test
    void isOnlyValidAac_VideoFile_p869_ReturnsFalse() throws IOException {
        byte[] videoBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "3d93bb7c8d97d77a66924076cda491d9877d4bf0ca101f6ab88f5db2f6846859.mp4"));
        MultipartFile file = new MockMultipartFile("file", "video.mp4", "video/mp4", videoBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "视频文件应被拒绝");
    }

    @Test
    void isOnlyValidAac_PngFile_ReturnsFalse() throws IOException {
        byte[] imageBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-06-19_153249_337.png"));
        MultipartFile file = new MockMultipartFile("file", "image.png", "image/png", imageBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "图片文件应被拒绝");
    }

    @Test
    void isOnlyValidAac_PngFile_20250905_ReturnsFalse() throws IOException {
        byte[] imageBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-09-05_152508_390.png"));
        MultipartFile file = new MockMultipartFile("file", "image.png", "image/png", imageBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "图片文件应被拒绝");
    }

    @Test
    void isOnlyValidAac_PngFile_20260104_ReturnsFalse() throws IOException {
        byte[] imageBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_20260104161030_185_17.png"));
        MultipartFile file = new MockMultipartFile("file", "image.png", "image/png", imageBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "图片文件应被拒绝");
    }

    // ==================== 边界条件测试 ====================

    @Test
    void isOnlyValidAac_EmptyFile_ReturnsFalse() {
        MultipartFile file = new MockMultipartFile("file", "empty.m4a", "audio/mp4", new byte[0]);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "空文件应被拒绝");
    }

    @Test
    void isOnlyValidAac_FileTooLarge_ReturnsFalse() {
        // 3MB > 2MB limit
        MultipartFile file = new MockMultipartFile("file", "large.m4a", "audio/mp4", new byte[3 * 1024 * 1024]);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "超过 2MB 的文件应被拒绝");
    }

    @Test
    void isOnlyValidAac_FakeAudioByRenamedImage_ReturnsFalse() throws IOException {
        // 图片伪装成 m4a
        byte[] pngBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-06-19_153249_337.png"));
        MultipartFile file = new MockMultipartFile("file", "fake.m4a", "audio/mp4", pngBytes);
        assertFalse(AudioAacOnlyValidator.isOnlyValidAac(file), "图片伪装成 m4a 应被拒绝");
    }
}
