package com.example.usermanagement.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.assertj.core.api.Assertions.*;

/**
 * ImageTypeDetector 工具类的基本测试（恢复版本）
 */
@DisplayName("图片类型检测工具类测试")
class ImageTypeDetectorTest {

    // 测试用的图片文件头字节数据
    private static final byte[] JPEG_HEADER = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};
    private static final byte[] PNG_HEADER = {(byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A};
    private static final byte[] GIF87A_HEADER = {(byte) 0x47, (byte) 0x49, (byte) 0x46, (byte) 0x38, (byte) 0x37, (byte) 0x61};
    private static final byte[] BMP_HEADER = {(byte) 0x42, (byte) 0x4D};
    private static final byte[] NON_IMAGE_HEADER = {(byte) 0x25, (byte) 0x50, (byte) 0x44, (byte) 0x46}; // PDF header

    @Nested
    @DisplayName("通过字节数组检测图片类型")
    class DetectByByteArrayTest {

        @Test
        @DisplayName("应该正确识别JPEG图片")
        void shouldDetectJpegImage() {
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(JPEG_HEADER);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.JPG);
            assertThat(result.hasError()).isFalse();
        }

        @Test
        @DisplayName("应该正确识别PNG图片")
        void shouldDetectPngImage() {
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(PNG_HEADER);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.PNG);
            assertThat(result.hasError()).isFalse();
        }

        @Test
        @DisplayName("应该正确识别GIF图片")
        void shouldDetectGifImage() {
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(GIF87A_HEADER);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.GIF);
            assertThat(result.hasError()).isFalse();
        }

        @Test
        @DisplayName("应该正确识别BMP图片")
        void shouldDetectBmpImage() {
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(BMP_HEADER);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.BMP);
            assertThat(result.hasError()).isFalse();
        }

        @Test
        @DisplayName("应该正确识别非图片文件")
        void shouldDetectNonImageFile() {
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(NON_IMAGE_HEADER);
            
            assertThat(result.isImage()).isFalse();
            assertThat(result.getImageType()).isNull();
            assertThat(result.hasError()).isFalse();
        }

        @Test
        @DisplayName("空字节数组应该返回错误")
        void shouldReturnErrorForEmptyByteArray() {
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(new byte[0]);
            
            assertThat(result.isImage()).isFalse();
            assertThat(result.hasError()).isTrue();
            assertThat(result.getErrorMessage()).contains("文件内容为空");
        }

        @Test
        @DisplayName("null字节数组应该返回错误")
        void shouldReturnErrorForNullByteArray() {
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType((byte[]) null);
            
            assertThat(result.isImage()).isFalse();
            assertThat(result.hasError()).isTrue();
            assertThat(result.getErrorMessage()).contains("文件内容为空");
        }
    }

    @Nested
    @DisplayName("工具方法测试")
    class UtilityMethodsTest {

        @Test
        @DisplayName("应该获取所有支持的图片类型")
        void shouldGetSupportedImageTypes() {
            ImageTypeDetector.ImageType[] types = ImageTypeDetector.getSupportedImageTypes();
            
            assertThat(types).isNotEmpty();
            assertThat(types).contains(
                ImageTypeDetector.ImageType.JPG,
                ImageTypeDetector.ImageType.PNG,
                ImageTypeDetector.ImageType.GIF,
                ImageTypeDetector.ImageType.BMP
            );
        }

        @Test
        @DisplayName("应该正确检查支持的图片类型")
        void shouldCheckSupportedImageType() {
            assertThat(ImageTypeDetector.isSupportedImageType("JPEG")).isTrue();
            assertThat(ImageTypeDetector.isSupportedImageType("JPG")).isTrue(); // JPG是JPEG的别名
            assertThat(ImageTypeDetector.isSupportedImageType("jpg")).isTrue(); // 不区分大小写
            assertThat(ImageTypeDetector.isSupportedImageType("PNG")).isTrue();
            assertThat(ImageTypeDetector.isSupportedImageType("GIF")).isTrue();
            assertThat(ImageTypeDetector.isSupportedImageType("BMP")).isTrue();
            assertThat(ImageTypeDetector.isSupportedImageType("HEIC")).isTrue(); // HEIC是HEIF的别名
            
            assertThat(ImageTypeDetector.isSupportedImageType("UNKNOWN")).isFalse();
            assertThat(ImageTypeDetector.isSupportedImageType("")).isFalse();
            assertThat(ImageTypeDetector.isSupportedImageType(null)).isFalse();
        }
    }
}