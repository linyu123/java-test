package com.example.usermanagement.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ImageCropUtil 单元测试
 */
@DisplayName("ImageCropUtil 图片裁剪参数处理工具测试")
class ImageCropUtilTest {

    @Nested
    @DisplayName("hasCropParams() - 判断是否包含裁剪参数")
    class HasCropParamsTests {

        @Test
        @DisplayName("应该识别标准的c_zoom,w_1080格式")
        void shouldRecognizeStandardCropParams() {
            String url = "http://e8fefd0dff0dd.cdn.sohucs.com/c_zoom,w_1080/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg";
            assertThat(ImageCropUtil.hasCropParams(url)).isTrue();
        }

        @Test
        @DisplayName("应该识别c_fill,w_800,h_600格式")
        void shouldRecognizeFillCropParams() {
            String url = "https://cdn.example.com/c_fill,w_800,h_600/image_123.png";
            assertThat(ImageCropUtil.hasCropParams(url)).isTrue();
        }

        @Test
        @DisplayName("应该识别简单的w_1920,h_1080格式")
        void shouldRecognizeSimpleWidthHeightParams() {
            String url = "http://img.sohu.com/w_1920,h_1080/photo_abc.jpg";
            assertThat(ImageCropUtil.hasCropParams(url)).isTrue();
        }

        @Test
        @DisplayName("应该识别resize_w_500格式")
        void shouldRecognizeResizeParams() {
            String url = "https://cdn.test.com/resize_w_500/banner.gif";
            assertThat(ImageCropUtil.hasCropParams(url)).isTrue();
        }

        @Test
        @DisplayName("不包含裁剪参数的URL应该返回false")
        void shouldReturnFalseForNormalUrl() {
            String url = "http://e8fefd0dff0dd.cdn.sohucs.com/test_200232/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg";
            assertThat(ImageCropUtil.hasCropParams(url)).isFalse();
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("空值和null应该返回false")
        void shouldReturnFalseForNullOrEmpty(String url) {
            assertThat(ImageCropUtil.hasCropParams(url)).isFalse();
        }

        @Test
        @DisplayName("路径中包含数字但不是裁剪参数应该返回false")
        void shouldReturnFalseForPathWithNumbers() {
            String url = "http://cdn.example.com/folder123/image.jpg";
            assertThat(ImageCropUtil.hasCropParams(url)).isFalse();
        }

        @Test
        @DisplayName("应该识别h_600,w_800格式")
        void shouldRecognizeHeightWidthParams() {
            String url = "http://cdn.example.com/h_600,w_800/image.jpg";
            assertThat(ImageCropUtil.hasCropParams(url)).isTrue();
        }

        @Test
        @DisplayName("普通路径test_200232不应该被识别为裁剪参数")
        void shouldNotRecognizeNormalPathWithUnderscore() {
            String url = "http://e8fefd0dff0dd.cdn.sohucs.com/test_200232/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg";
            assertThat(ImageCropUtil.hasCropParams(url)).isFalse();
        }

        @Test
        @DisplayName("普通路径user_123不应该被识别为裁剪参数")
        void shouldNotRecognizeUserFolder() {
            String url = "http://cdn.com/user_123/image.jpg";
            assertThat(ImageCropUtil.hasCropParams(url)).isFalse();
        }

        @Test
        @DisplayName("普通路径folder_abc不应该被识别为裁剪参数")
        void shouldNotRecognizeFolderWithLetters() {
            String url = "http://cdn.com/folder_abc/test.png";
            assertThat(ImageCropUtil.hasCropParams(url)).isFalse();
        }
    }

    @Nested
    @DisplayName("removeCropParams() - 移除裁剪参数")
    class RemoveCropParamsTests {

        @Test
        @DisplayName("应该正确移除c_zoom,w_1080参数")
        void shouldRemoveStandardCropParams() {
            String input = "https://e3f49eaa46b57.cdn.sohucs.com/c_zoom,w_1080/300176/2026/1/9/18/30/06816110-26cf-4033-9140-5fe283f009e2.jpg";
            String expected = "https://e3f49eaa46b57.cdn.sohucs.com/300176/2026/1/9/18/30/06816110-26cf-4033-9140-5fe283f009e2.jpg";

            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("应该正确移除c_fill,w_800,h_600参数")
        void shouldRemoveFillCropParams() {
            String input = "https://cdn.example.com/c_fill,w_800,h_600/image_123.png";
            String expected = "https://cdn.example.com/image_123.png";

            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("应该正确移除w_1920,h_1080参数")
        void shouldRemoveWidthHeightParams() {
            String input = "http://img.sohu.com/w_1920,h_1080/photo_abc.jpg";
            String expected = "http://img.sohu.com/photo_abc.jpg";

            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("不包含裁剪参数的URL应该保持不变")
        void shouldKeepNormalUrlUnchanged() {
            String url = "http://e8fefd0dff0dd.cdn.sohucs.com/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg";

            String result = ImageCropUtil.removeCropParams(url);

            assertThat(result).isEqualTo(url);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("空值和null应该返回原值")
        void shouldReturnOriginalForNullOrEmpty(String url) {
            String result = ImageCropUtil.removeCropParams(url);
            assertThat(result).isEqualTo(url);
        }

        @Test
        @DisplayName("应该保留图片文件扩展名")
        void shouldPreserveFileExtension() {
            String input = "https://cdn.test.com/w_500/image.webp";
            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).endsWith(".webp");
        }

        @Test
        @DisplayName("应该处理多级路径的图片URL")
        void shouldHandleMultiLevelPath() {
            String input = "http://cdn.example.com/c_zoom,w_800/folder/subfolder/image.jpg";
            String expected = "http://cdn.example.com/folder/subfolder/image.jpg";

            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("应该保留HTTPS协议")
        void shouldPreserveHttpsProtocol() {
            String input = "https://secure.cdn.com/w_1080/secure_image.jpg";
            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).startsWith("https://");
        }

        @Test
        @DisplayName("普通路径test_200232不应该被处理")
        void shouldNotProcessNormalPathWithUnderscore() {
            String url = "http://e8fefd0dff0dd.cdn.sohucs.com/test_200232/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg";
            String result = ImageCropUtil.removeCropParams(url);

            assertThat(result).isEqualTo(url);
        }

        @Test
        @DisplayName("普通路径user_123不应该被处理")
        void shouldNotProcessUserFolder() {
            String url = "http://cdn.com/user_123/image.jpg";
            String result = ImageCropUtil.removeCropParams(url);

            assertThat(result).isEqualTo(url);
        }
    }

    @Nested
    @DisplayName("removeCropParams(String[]) - 批量移除裁剪参数")
    class RemoveCropParamsArrayTests {

        @Test
        @DisplayName("应该批量移除多个URL的裁剪参数")
        void shouldRemoveCropParamsFromMultipleUrls() {
            String[] input = {
                "http://cdn.com/w_800/img1.jpg",
                "http://cdn.com/c_zoom,w_1080/img2.png",
                "http://cdn.com/img3.gif"
            };

            String[] result = ImageCropUtil.removeCropParams(input);

            assertThat(result).hasSize(3);
            assertThat(result[0]).isEqualTo("http://cdn.com/img1.jpg");
            assertThat(result[1]).isEqualTo("http://cdn.com/img2.png");
            assertThat(result[2]).isEqualTo("http://cdn.com/img3.gif");
        }

        @Test
        @DisplayName("空数组应该返回空数组")
        void shouldReturnEmptyArrayForEmptyInput() {
            String[] input = {};
            String[] result = ImageCropUtil.removeCropParams(input);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("null数组应该返回null")
        void shouldReturnNullForNullInput() {
            String[] nullArray = null;
            String[] result = ImageCropUtil.removeCropParams(nullArray);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("应该正确处理混合URL数组")
        void shouldHandleMixedUrlArray() {
            String[] input = {
                "http://cdn.com/w_800/img1.jpg",
                null,
                "",
                "http://cdn.com/normal.png"
            };

            String[] result = ImageCropUtil.removeCropParams(input);

            assertThat(result).hasSize(4);
            assertThat(result[0]).isEqualTo("http://cdn.com/img1.jpg");
            assertThat(result[1]).isNull();
            assertThat(result[2]).isEmpty();
            assertThat(result[3]).isEqualTo("http://cdn.com/normal.png");
        }
    }

    @Nested
    @DisplayName("getCropParams() - 获取裁剪参数")
    class GetCropParamsTests {

        @Test
        @DisplayName("应该提取c_zoom,w_1080参数")
        void shouldExtractStandardCropParams() {
            String url = "http://e8fefd0dff0dd.cdn.sohucs.com/c_zoom,w_1080/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg";

            String result = ImageCropUtil.getCropParams(url);

            assertThat(result).isEqualTo("c_zoom,w_1080");
        }

        @Test
        @DisplayName("应该提取c_fill,w_800,h_600参数")
        void shouldExtractFillCropParams() {
            String url = "https://cdn.example.com/c_fill,w_800,h_600/image_123.png";

            String result = ImageCropUtil.getCropParams(url);

            assertThat(result).isEqualTo("c_fill,w_800,h_600");
        }

        @Test
        @DisplayName("应该提取w_1920,h_1080参数")
        void shouldExtractWidthHeightParams() {
            String url = "http://img.sohu.com/w_1920,h_1080/photo_abc.jpg";

            String result = ImageCropUtil.getCropParams(url);

            assertThat(result).isEqualTo("w_1920,h_1080");
        }

        @Test
        @DisplayName("不包含裁剪参数应该返回null")
        void shouldReturnNullForNormalUrl() {
            String url = "http://cdn.example.com/image.jpg";

            String result = ImageCropUtil.getCropParams(url);

            assertThat(result).isNull();
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("空值和null应该返回null")
        void shouldReturnNullForNullOrEmpty(String url) {
            String result = ImageCropUtil.getCropParams(url);
            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("边界场景和特殊情况测试")
    class EdgeCasesTests {

        @Test
        @DisplayName("应该处理端口号的URL")
        void shouldHandleUrlWithPort() {
            String input = "http://cdn.example.com:8080/w_800/image.jpg";
            String expected = "http://cdn.example.com:8080/image.jpg";

            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("应该处理包含中文的图片名")
        void shouldHandleChineseFilename() {
            String input = "http://cdn.com/w_800/图片_测试.jpg";
            String expected = "http://cdn.com/图片_测试.jpg";

            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("应该处理query参数的URL")
        void shouldHandleUrlWithQueryParams() {
            String input = "http://cdn.com/w_800/image.jpg?v=123&token=abc";
            String expected = "http://cdn.com/image.jpg?v=123&token=abc";

            String result = ImageCropUtil.removeCropParams(input);

            assertThat(result).isEqualTo(expected);
        }

        @ParameterizedTest
        @ValueSource(strings = {
            "http://cdn.com/c_zoom,w_1080/",
            "http://cdn.com/w_800/image",
            "http://cdn.com/resize_w_500/test.jpg.bak"
        })
        @DisplayName("应该处理各种边界URL格式")
        void shouldHandleVariousUrlFormats(String url) {
            // 不应该抛异常
            String result = ImageCropUtil.removeCropParams(url);
            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("应该区分路径中的数字和裁剪参数")
        void shouldDistinguishBetweenPathNumbersAndCropParams() {
            String url = "http://cdn.com/folder123/image456.jpg";

            boolean hasCrop = ImageCropUtil.hasCropParams(url);
            String result = ImageCropUtil.removeCropParams(url);

            assertThat(hasCrop).isFalse();
            assertThat(result).isEqualTo(url);
        }
    }
}
