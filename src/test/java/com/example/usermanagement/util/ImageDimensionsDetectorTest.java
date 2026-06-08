package com.example.usermanagement.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import java.io.*;

import static org.assertj.core.api.Assertions.*;

/**
 * ImageTypeDetector 图片尺寸检测功能测试
 */
@DisplayName("图片尺寸检测功能测试")
class ImageDimensionsDetectorTest {

    @Nested
    @DisplayName("图片尺寸检测测试")
    class ImageDimensionsTest {

        @Test
        @DisplayName("应该正确解析PNG图片尺寸")
        void shouldExtractPngDimensions() {
            // 构造一个完整的PNG文件头（宽度100，高度200）
            byte[] pngWithDimensions = {
                (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A, // PNG签名
                0x00, 0x00, 0x00, 0x0D, // IHDR块长度
                0x49, 0x48, 0x44, 0x52, // IHDR
                0x00, 0x00, 0x00, 0x64, // 宽度 100
                0x00, 0x00, 0x00, (byte) 0xC8 // 高度 200
            };
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(pngWithDimensions, true);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.PNG);
            assertThat(result.hasDimensions()).isTrue();
            assertThat(result.getDimensions().getWidth()).isEqualTo(100);
            assertThat(result.getDimensions().getHeight()).isEqualTo(200);
        }

        @Test
        @DisplayName("应该正确解析GIF图片尺寸")
        void shouldExtractGifDimensions() {
            // 构造一个完整的GIF文件头（宽度150，高度120）
            byte[] gifWithDimensions = {
                (byte) 0x47, (byte) 0x49, (byte) 0x46, (byte) 0x38, (byte) 0x39, (byte) 0x61, // GIF89a签名
                (byte) 0x96, 0x00, // 宽度 150 (小端字节序)
                0x78, 0x00 // 高度 120 (小端字节序)
            };
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(gifWithDimensions, true);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.GIF);
            assertThat(result.hasDimensions()).isTrue();
            assertThat(result.getDimensions().getWidth()).isEqualTo(150);
            assertThat(result.getDimensions().getHeight()).isEqualTo(120);
        }

        @Test
        @DisplayName("应该正确解析BMP图片尺寸")
        void shouldExtractBmpDimensions() {
            // 构造一个完整的BMP文件头（宽度320，高度240）
            byte[] bmpWithDimensions = new byte[26];
            bmpWithDimensions[0] = 0x42; // 'B'
            bmpWithDimensions[1] = 0x4D; // 'M'
            // 填充其他字节为0
            for (int i = 2; i < 18; i++) {
                bmpWithDimensions[i] = 0;
            }
            // 宽度 320 (小端字节序，从第18个字节开始)
            bmpWithDimensions[18] = 0x40; // 320 & 0xFF
            bmpWithDimensions[19] = 0x01; // (320 >> 8) & 0xFF
            bmpWithDimensions[20] = 0x00;
            bmpWithDimensions[21] = 0x00;
            // 高度 240 (小端字节序)
            bmpWithDimensions[22] = (byte) 0xF0; // 240 & 0xFF
            bmpWithDimensions[23] = 0x00; // (240 >> 8) & 0xFF
            bmpWithDimensions[24] = 0x00;
            bmpWithDimensions[25] = 0x00;
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(bmpWithDimensions, true);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.BMP);
            assertThat(result.hasDimensions()).isTrue();
            assertThat(result.getDimensions().getWidth()).isEqualTo(320);
            assertThat(result.getDimensions().getHeight()).isEqualTo(240);
        }

        @Test
        @DisplayName("应该正确解析ICO图片尺寸")
        void shouldExtractIcoDimensions() {
            // 构造一个完整的ICO文件头（32x32）
            byte[] icoWithDimensions = {
                0x00, 0x00, 0x01, 0x00, // ICO签名和类型
                0x01, 0x00, // 图像数量
                0x20, 0x20 // 宽度和高度 (32x32)
            };
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(icoWithDimensions, true);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.ICO);
            assertThat(result.hasDimensions()).isTrue();
            assertThat(result.getDimensions().getWidth()).isEqualTo(32);
            assertThat(result.getDimensions().getHeight()).isEqualTo(32);
        }

        @Test
        @DisplayName("ICO格式0值应该被解释为256像素")
        void shouldInterpretZeroAs256ForIco() {
            // 构造一个ICO文件头，0值表示256像素
            byte[] icoWithZeroSize = {
                0x00, 0x00, 0x01, 0x00, // ICO签名和类型
                0x01, 0x00, // 图像数量
                0x00, 0x00 // 宽度和高度 (0表示256)
            };
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(icoWithZeroSize, true);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.ICO);
            assertThat(result.hasDimensions()).isTrue();
            assertThat(result.getDimensions().getWidth()).isEqualTo(256);
            assertThat(result.getDimensions().getHeight()).isEqualTo(256);
        }

        @Test
        @DisplayName("不包含尺寸信息时应该返回null")
        void shouldReturnNullDimensionsWhenNotRequested() {
            byte[] pngHeader = {
                (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, 
                (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A
            };
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(pngHeader, false);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.PNG);
            assertThat(result.hasDimensions()).isFalse();
            assertThat(result.getDimensions()).isNull();
        }

        @Test
        @DisplayName("对于不支持的格式应该返回null尺寸")
        void shouldReturnNullDimensionsForUnsupportedFormat() {
            byte[] heicHeader = {
                (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, 
                (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, 
                (byte) 0x68, (byte) 0x65, (byte) 0x69, (byte) 0x63
            };
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(heicHeader, true);
            
            assertThat(result.isImage()).isTrue();
            assertThat(result.getImageType()).isEqualTo(ImageTypeDetector.ImageType.HEIF);
            assertThat(result.hasDimensions()).isFalse();
            assertThat(result.getDimensions()).isNull();
        }

        @Test
        @DisplayName("数据不足时应该返回null尺寸")
        void shouldReturnNullDimensionsForInsufficientData() {
            // 使用一个非图片格式的数据
            byte[] nonImageData = {
                (byte) 0x25, (byte) 0x50, (byte) 0x44, (byte) 0x46 // PDF文件头
            };
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(nonImageData, true);
            
            // 非图片文件应该返回非图片结果
            assertThat(result.isImage()).isFalse();
            assertThat(result.getImageType()).isNull();
            assertThat(result.hasDimensions()).isFalse();
            assertThat(result.getDimensions()).isNull();
        }

        @Test
        @DisplayName("测试ImageDimensions类的基本功能")
        void shouldTestImageDimensionsClass() {
            ImageTypeDetector.ImageDimensions dimensions1 = new ImageTypeDetector.ImageDimensions(100, 200);
            ImageTypeDetector.ImageDimensions dimensions2 = new ImageTypeDetector.ImageDimensions(100, 200);
            ImageTypeDetector.ImageDimensions dimensions3 = new ImageTypeDetector.ImageDimensions(150, 300);
            
            // 测试getter方法
            assertThat(dimensions1.getWidth()).isEqualTo(100);
            assertThat(dimensions1.getHeight()).isEqualTo(200);
            
            // 测试toString方法
            assertThat(dimensions1.toString()).isEqualTo("100x200");
            
            // 测试equals方法
            assertThat(dimensions1).isEqualTo(dimensions2);
            assertThat(dimensions1).isNotEqualTo(dimensions3);
            assertThat(dimensions1).isNotEqualTo(null);
            assertThat(dimensions1).isNotEqualTo("not a dimension object");
            
            // 测试hashCode方法
            assertThat(dimensions1.hashCode()).isEqualTo(dimensions2.hashCode());
        }
    }

    @Nested
    @DisplayName("便利方法测试")
    class ConvenienceMethodsTest {

        @Test
        @DisplayName("detectImageType方法应该与detectImageTypeAndDimensions(false)等效")
        void shouldMatchOriginalDetectImageType() {
            byte[] pngHeader = {
                (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, 
                (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A
            };
            
            ImageTypeDetector.ImageDetectionResult result1 = ImageTypeDetector.detectImageType(pngHeader);
            ImageTypeDetector.ImageDetectionResult result2 = ImageTypeDetector.detectImageTypeAndDimensions(pngHeader, false);
            
            assertThat(result1.isImage()).isEqualTo(result2.isImage());
            assertThat(result1.getImageType()).isEqualTo(result2.getImageType());
            assertThat(result1.hasError()).isEqualTo(result2.hasError());
            assertThat(result1.hasDimensions()).isEqualTo(result2.hasDimensions());
        }

        @Test
        @DisplayName("toString方法应该包含尺寸信息")
        void shouldIncludeDimensionsInToString() {
            byte[] pngWithDimensions = {
                (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
                0x00, 0x00, 0x00, 0x64, 0x00, 0x00, 0x00, (byte) 0xC8
            };
            
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(pngWithDimensions, true);
            
            String resultString = result.toString();
            assertThat(resultString).contains("Image Type: PNG");
            assertThat(resultString).contains("Dimensions: 100x200");
        }

        @Test
         public void testDetectImageTypeAndDimensions() { 

            File fileDir = new File("/Users/xinfazhang/work/工作/特殊图片");
            File[] files = fileDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageTypeAndDimensions(file, true);
                    System.out.println(file.getName() + ": " + result.getImageType().getName());
                }
            }                        
        }
    }
}