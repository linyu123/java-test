package com.example.usermanagement.util;

import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class AudioValidatorTest {

    private static final String TEST_AUDIO_DIR = "/Users/xinfazhang/test/audio";

    // MP3 格式校验（FFmpeg 支持）
    @Test
    void isValidAudio_Mp3Format_龙婉0_ReturnsTrue() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "龙婉0.mp3", "audio/mpeg",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "龙婉0.mp3"))
        );
        assertTrue(AudioValidator.isValidAudio(file), "MP3 时长 13.68s，应该通过");
    }

    @Test
    void isValidAudio_Mp3Format_龙婉1_ReturnsTrue() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "龙婉1.mp3", "audio/mpeg",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "龙婉1.mp3"))
        );
        assertTrue(AudioValidator.isValidAudio(file), "MP3 时长 4.8s，应该通过");
    }

    @Test
    void isValidAudio_Mp3Format_龙婉2_ReturnsTrue() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "龙婉2.mp3", "audio/mpeg",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "龙婉2.mp3"))
        );
        assertTrue(AudioValidator.isValidAudio(file), "MP3 时长 7.5s，应该通过");
    }

    // 视频文件应返回 false
    @Test
    void isValidAudio_VideoFile_AnimateDiff_ipcoy_ReturnsFalse() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "AnimateDiff_00001_ipcoy_1757131091.mp4", "video/mp4",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "AnimateDiff_00001_ipcoy_1757131091.mp4"))
        );
        assertFalse(AudioValidator.isValidAudio(file), "视频文件应被拒绝");
    }

    @Test
    void isValidAudio_VideoFile_AnimateDiff_jjyin_ReturnsFalse() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "AnimateDiff_00001_jjyin_1754271805.mp4", "video/mp4",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "AnimateDiff_00001_jjyin_1754271805.mp4"))
        );
        assertFalse(AudioValidator.isValidAudio(file), "视频文件应被拒绝");
    }

    @Test
    void isValidAudio_VideoFile_AnimateDiff_p82_ReturnsFalse() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "AnimateDiff_00001_p82_vkely_1757609307.mp4", "video/mp4",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "AnimateDiff_00001_p82_vkely_1757609307.mp4"))
        );
        assertFalse(AudioValidator.isValidAudio(file), "视频文件应被拒绝");
    }

    // 图片文件应返回 false
    @Test
    void isValidAudio_PngFile_微信图片_2025_06_19_ReturnsFalse() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "微信图片_2025-06-19_153249_337.png", "image/png",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-06-19_153249_337.png"))
        );
        assertFalse(AudioValidator.isValidAudio(file), "图片文件应被拒绝");
    }

    @Test
    void isValidAudio_PngFile_微信图片_2025_09_05_ReturnsFalse() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "微信图片_2025-09-05_152508_390.png", "image/png",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-09-05_152508_390.png"))
        );
        assertFalse(AudioValidator.isValidAudio(file), "图片文件应被拒绝");
    }

    @Test
    void isValidAudio_PngFile_微信图片_20260104_ReturnsFalse() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "微信图片_20260104161030_185_17.png", "image/png",
                Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_20260104161030_185_17.png"))
        );
        assertFalse(AudioValidator.isValidAudio(file), "图片文件应被拒绝");
    }

    // 空文件和大文件
    @Test
    void isValidAudio_EmptyFile_ReturnsFalse() {
        MultipartFile emptyFile = new MockMultipartFile("file", "empty.mp3", "audio/mpeg", new byte[0]);
        assertFalse(AudioValidator.isValidAudio(emptyFile), "空文件应被拒绝");
    }

    @Test
    void isValidAudio_FileTooLarge_ReturnsFalse() {
        // 3MB > 2MB limit
        MultipartFile largeFile = new MockMultipartFile("file", "large.mp3", "audio/mpeg", new byte[3 * 1024 * 1024]);
        assertFalse(AudioValidator.isValidAudio(largeFile), "超过 2MB 的文件应被拒绝");
    }

    // 伪造文件（图片改扩展名）
    @Test
    void isValidAudio_FakeAudioByRenamedImage_ReturnsFalse() throws IOException {
        byte[] pngBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-06-19_153249_337.png"));
        MultipartFile fakeFile = new MockMultipartFile("file", "fake.mp3", "audio/mpeg", pngBytes);
        assertFalse(AudioValidator.isValidAudio(fakeFile), "图片伪装成 MP3 应被拒绝");
    }
}
