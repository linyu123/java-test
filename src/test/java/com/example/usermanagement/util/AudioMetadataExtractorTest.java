package com.example.usermanagement.util;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.example.usermanagement.util.AudioMetadataExtractor.*;
import static org.junit.jupiter.api.Assertions.*;

class AudioMetadataExtractorTest {

    private static final String TEST_AUDIO_DIR = "/Users/xinfazhang/test/audio";

    // ==================== AAC 音频：code=0, metadata 完整 ====================

    @Test
    void extract_AacM4a_001025_ReturnsSuccess() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "001025c93a8e401d93997e9586ec977f.m4a"));
        MultipartFile file = new MockMultipartFile("file", "001025c93a8e401d93997e9586ec977f.m4a", "audio/mp4", audioBytes);

        AudioMetadataResult result = AudioMetadataExtractor.extract(file);

        assertEquals(CODE_SUCCESS, result.code());
        assertEquals("ok", result.message());
        assertNotNull(result.metadata());
        assertEquals("audio", result.metadata().codecType(), "纯音频只有 audio 流");
        assertEquals("aac", result.metadata().codecName());
        assertTrue(result.metadata().getDurationSeconds() > 0);
    }

    @Test
    void extract_AacM4a_0016e8_ReturnsSuccess() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "0016e832536244399c7e9cc72993a523.m4a"));
        MultipartFile file = new MockMultipartFile("file", "0016e832536244399c7e9cc72993a523.m4a", "audio/mp4", audioBytes);

        AudioMetadataResult result = AudioMetadataExtractor.extract(file);

        assertEquals(CODE_SUCCESS, result.code());
        assertEquals("audio", result.metadata().codecType());
        assertEquals("aac", result.metadata().codecName());
        assertTrue(result.metadata().getDurationSeconds() > 0);
    }

    // ==================== MP3 音频：code=0, codec_name=mp3 ====================

    @Test
    void extract_Mp3_ReturnsSuccessWithMp3Codec() throws IOException {
        byte[] audioBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "龙婉0.mp3"));
        MultipartFile file = new MockMultipartFile("file", "龙婉0.mp3", "audio/mpeg", audioBytes);

        AudioMetadataResult result = AudioMetadataExtractor.extract(file);

        assertEquals(CODE_SUCCESS, result.code());
        assertEquals("audio", result.metadata().codecType());
        assertEquals("mp3", result.metadata().codecName());
        assertTrue(result.metadata().getDurationSeconds() > 0);
    }

    // ==================== 视频文件 ====================

    @Test
    void extract_VideoFile_ReturnsSuccess() throws IOException {
        byte[] videoBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "AnimateDiff_00001_ipcoy_1757131091.mp4"));
        MultipartFile file = new MockMultipartFile("file", "video.mp4", "video/mp4", videoBytes);

        AudioMetadataResult result = AudioMetadataExtractor.extract(file);

        assertEquals(CODE_SUCCESS, result.code());
        assertNotNull(result.metadata());
        // 多流拼接，codecType 包含 video
        assertTrue(result.metadata().codecType().contains("video"), "视频文件 codecType 应包含 video");
    }

    // ==================== 图片文件：ffprobe 正常返回但无音频流数据 ====================

    @Test
    void extract_PngImage_ReturnsSuccess() throws IOException {
        byte[] imageBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-06-19_153249_337.png"));
        MultipartFile file = new MockMultipartFile("file", "image.png", "image/png", imageBytes);

        AudioMetadataResult result = AudioMetadataExtractor.extract(file);

        // ffprobe 将图片识别为 video 流，codec_name=png
        // 上游通过 codecName 判断是否为图片
        assertEquals(CODE_SUCCESS, result.code());
        assertNotNull(result.metadata());
        assertEquals("video", result.metadata().codecType());
        assertEquals("png", result.metadata().codecName());
    }

    // ==================== 空文件：code=1 ====================

    @Test
    void extract_EmptyFile_ReturnsEmptyFile() {
        MultipartFile file = new MockMultipartFile("file", "empty.m4a", "audio/mp4", new byte[0]);

        AudioMetadataResult result = AudioMetadataExtractor.extract(file);

        assertEquals(CODE_EMPTY_FILE, result.code());
        assertNull(result.metadata());
    }

    // ==================== 伪造文件：图片改扩展名，依内容识别 ====================

    @Test
    void extract_PngRenamedToM4a_ReturnsSuccess() throws IOException {
        byte[] pngBytes = Files.readAllBytes(Path.of(TEST_AUDIO_DIR, "微信图片_2025-06-19_153249_337.png"));
        MultipartFile file = new MockMultipartFile("file", "fake.m4a", "audio/mp4", pngBytes);

        AudioMetadataResult result = AudioMetadataExtractor.extract(file);

        // 扩展名是 .m4a 但内容是图片，ffprobe 按内容识别为 png
        // 上游通过 codecName="png" 来判断是伪装文件
        assertEquals(CODE_SUCCESS, result.code());
        assertNotNull(result.metadata());
        assertEquals("video", result.metadata().codecType());
        assertEquals("png", result.metadata().codecName(), "图片伪装成 m4a，ffprobe 识别为 png");
    }

    // ==================== AudioMetadata record 单元测试 ====================

    @Test
    void audioMetadata_Constructor_StoresAllFields() {
        AudioMetadata meta = new AudioMetadata("audio", "aac", "3.5");

        assertEquals("audio", meta.codecType());
        assertEquals("aac", meta.codecName());
        assertEquals("3.5", meta.duration());
    }

    @Test
    void audioMetadata_MultiStream_JoinedWithSlash() {
        // 视频+音频：codecType="video/audio", codecName="h264/aac"
        AudioMetadata meta = new AudioMetadata("video/audio", "h264/aac", "40.124127");

        assertTrue(meta.codecType().contains("video"), "应包含 video");
        assertTrue(meta.codecType().contains("audio"), "应包含 audio");
        assertTrue(meta.codecName().contains("h264"));
        assertTrue(meta.codecName().contains("aac"));
    }

    @Test
    void audioMetadata_NullFields_Allowed() {
        AudioMetadata meta = new AudioMetadata(null, null, null);

        assertNull(meta.codecType());
        assertNull(meta.codecName());
        assertNull(meta.duration());
    }

    @Test
    void getDurationSeconds_ValidValue_ReturnsParsedDouble() {
        AudioMetadata meta = new AudioMetadata("audio", "aac", "12.345");
        assertEquals(12.345, meta.getDurationSeconds(), 0.001);
    }

    @Test
    void getDurationSeconds_NullDuration_ReturnsNegativeOne() {
        AudioMetadata meta = new AudioMetadata("audio", "aac", null);
        assertEquals(-1.0, meta.getDurationSeconds());
    }

    @Test
    void getDurationSeconds_EmptyDuration_ReturnsNegativeOne() {
        AudioMetadata meta = new AudioMetadata("audio", "aac", "");
        assertEquals(-1.0, meta.getDurationSeconds());
    }

    @Test
    void getDurationSeconds_InvalidValue_ReturnsNegativeOne() {
        AudioMetadata meta = new AudioMetadata("audio", "aac", "not-a-number");
        assertEquals(-1.0, meta.getDurationSeconds());
    }

    // ==================== AudioMetadataResult 结果码常量覆盖 ====================

    @Test
    void resultCodes_AreDistinct() {
        assertNotEquals(CODE_SUCCESS, CODE_EMPTY_FILE);
        assertNotEquals(CODE_SUCCESS, CODE_TIMEOUT);
        assertNotEquals(CODE_SUCCESS, CODE_NO_AUDIO_STREAM);
        assertNotEquals(CODE_SUCCESS, CODE_ERROR);
    }

    @Test
    void audioMetadataResult_Constructor_StoresAllFields() {
        AudioMetadata meta = new AudioMetadata("audio", "aac", "5.0");
        AudioMetadataResult result = new AudioMetadataResult(meta, CODE_SUCCESS, "ok");

        assertSame(meta, result.metadata());
        assertEquals(CODE_SUCCESS, result.code());
        assertEquals("ok", result.message());
    }
}
