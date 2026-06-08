package com.example.usermanagement.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

/**
 * ImageUrlUtil 单元测试
 */
@DisplayName("ImageUrlUtil 工具类测试")
class ImageUrlUtilTest {

    private ImageUrlUtil imageUrlUtil;

    @BeforeEach
    void setUp() {
        imageUrlUtil = new ImageUrlUtil();
    }

    @Test
    @DisplayName("应该识别标准的 news URL 格式")
    void shouldRecognizeNormalizedNewsUrl() {
        // given
        String validUrl = "http://e8fefd0dff0dd.cdn.sohucs.com/c_zoom,w_1080/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg";

        // when
        boolean result = imageUrlUtil.isNormalizedNewsUrl(validUrl);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("应该识别 HTTP 协议的 news URL")
    void shouldRecognizeHttpNewsUrl() {
        // given
        String httpUrl = "http://e3f49eaa46b57.cdn.sohucs.com/300176/2026/1/9/18/2/8ffd863a-243f-4d7c-b9cd-02de748e1c8d.png";

        httpUrl = "http://e3f49eaa46b57.cdn.sohucs.com/c_zoom,w_1080/300176/2026/1/9/18/2/8ffd863a-243f-4d7c-b9cd-02de748e1c8d.png";
        // when
        boolean result = imageUrlUtil.isNormalizedNDFSUrl(httpUrl);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("应该识别不同文件扩展名的 news URL")
    void shouldRecognizeNewsUrlWithDifferentExtensions() {
        // given
        String jpgUrl = "https://cdn.example.com/news_image_001.jpg";
        String pngUrl = "https://cdn.example.com/news_image_002.png";
        String webpUrl = "https://cdn.example.com/news_image_003.webp";
        String gifUrl = "https://cdn.example.com/news_image_004.gif";

        // when & then
        assertThat(imageUrlUtil.isNormalizedNewsUrl(jpgUrl)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNewsUrl(pngUrl)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNewsUrl(webpUrl)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNewsUrl(gifUrl)).isTrue();
    }

    @Test
    @DisplayName("应该识别包含子路径的 news URL")
    void shouldRecognizeNewsUrlWithPath() {
        // given
        String urlWithPath = "https://cdn.example.com/news_2024_article_name.jpeg";

        // when
        boolean result = imageUrlUtil.isNormalizedNewsUrl(urlWithPath);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("应该拒绝不包含 news_ 前缀的 URL")
    void shouldRejectUrlWithoutNewsPrefix() {
        // given
        String invalidUrl = "https://example.com/article_123.jpg";

        // when
        boolean result = imageUrlUtil.isNormalizedNewsUrl(invalidUrl);

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("应该拒绝没有文件扩展名的 news URL")
    void shouldRejectNewsUrlWithoutExtension() {
        // given
        String urlNoExtension = "https://example.com/news_article";

        // when
        boolean result = imageUrlUtil.isNormalizedNewsUrl(urlNoExtension);

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("应该拒绝 null 的 news URL")
    void shouldRejectNullNewsUrl() {
        // when & then
        assertThatThrownBy(() -> imageUrlUtil.isNormalizedNewsUrl(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("应该拒绝空字符串的 news URL")
    void shouldRejectEmptyNewsUrl() {
        // given
        String emptyUrl = "";

        // when
        boolean result = imageUrlUtil.isNormalizedNewsUrl(emptyUrl);

        // then
        assertThat(result).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ftp://example.com/news_image.jpg",  // 不支持的协议
            "example.com/news_image.jpg",        // 缺少协议
            "https://news_image.jpg",             // 缺少域名
            "https://example.com/image.jpg",      // 缺少 news_ 前缀
            "https://example.com/news_.jpg",      // news_ 后没有内容
            "https://example.com/News_image.jpg"  // 大小写敏感（如果是）
    })
    @DisplayName("应该拒绝各种无效的 news URL 格式")
    void shouldRejectInvalidNewsUrlFormats(String invalidUrl) {
        // when
        boolean result = imageUrlUtil.isNormalizedNewsUrl(invalidUrl);

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("应该识别标准的 NDFS URL 格式")
    void shouldRecognizeNormalizedNDFSUrl() {
        // given
        String validUrl = "https://example.com/300176_file_abc123.jpg";

        // when
        boolean result = imageUrlUtil.isNormalizedNDFSUrl(validUrl);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("应该识别 HTTP 协议的 NDFS URL")
    void shouldRecognizeHttpNDFSUrl() {
        // given
        String httpUrl = "http://storage.example.com/300176_data.png";

        // when
        boolean result = imageUrlUtil.isNormalizedNDFSUrl(httpUrl);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("应该识别不同文件扩展名的 NDFS URL")
    void shouldRecognizeNDFSUrlWithDifferentExtensions() {
        // given
        String jpgUrl = "https://cdn.example.com/300176_image_001.jpg";
        String pngUrl = "https://cdn.example.com/300176_image_002.png";
        String webpUrl = "https://cdn.example.com/300176_image_003.webp";
        String bmpUrl = "https://cdn.example.com/300176_image_004.bmp";

        // when & then
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(jpgUrl)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(pngUrl)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(webpUrl)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(bmpUrl)).isTrue();
    }

    @Test
    @DisplayName("应该识别包含长文件名的 NDFS URL")
    void shouldRecognizeNDFSUrlWithLongFilename() {
        // given
        String longFilename = "https://storage.example.com/300176_very_long_filename_with_multiple_underscores_and_numbers_123456.jpeg";

        // when
        boolean result = imageUrlUtil.isNormalizedNDFSUrl(longFilename);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("应该拒绝不包含 300176 前缀的 URL")
    void shouldRejectUrlWithout300176Prefix() {
        // given
        String invalidUrl = "https://example.com/file_123.jpg";

        // when
        boolean result = imageUrlUtil.isNormalizedNDFSUrl(invalidUrl);

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("应该拒绝没有文件扩展名的 NDFS URL")
    void shouldRejectNDFSUrlWithoutExtension() {
        // given
        String urlNoExtension = "https://example.com/300176_file";

        // when
        boolean result = imageUrlUtil.isNormalizedNDFSUrl(urlNoExtension);

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("应该拒绝 null 的 NDFS URL")
    void shouldRejectNullNDFSUrl() {
        // when & then
        assertThatThrownBy(() -> imageUrlUtil.isNormalizedNDFSUrl(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("应该拒绝空字符串的 NDFS URL")
    void shouldRejectEmptyNDFSUrl() {
        // given
        String emptyUrl = "";

        // when
        boolean result = imageUrlUtil.isNormalizedNDFSUrl(emptyUrl);

        // then
        assertThat(result).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ftp://example.com/300176_file.jpg",     // 不支持的协议
            "example.com/300176_file.jpg",           // 缺少协议
            "https://300176_file.jpg",                // 缺少域名
            "https://example.com/file.jpg",           // 缺少 300176 前缀
            "https://example.com/300176.jpg",         // 300176 后没有内容
            "https://example.com/300175_file.jpg"     // 错误的前缀
    })
    @DisplayName("应该拒绝各种无效的 NDFS URL 格式")
    void shouldRejectInvalidNDFSUrlFormats(String invalidUrl) {
        // when
        boolean result = imageUrlUtil.isNormalizedNDFSUrl(invalidUrl);

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("应该区分 news URL 和 NDFS URL")
    void shouldDistinguishBetweenNewsAndNDFSUrls() {
        // given
        String newsUrl = "https://example.com/news_article.jpg";
        String ndfsUrl = "https://example.com/300176_file.jpg";

        // when & then
        assertThat(imageUrlUtil.isNormalizedNewsUrl(newsUrl)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(newsUrl)).isFalse();

        assertThat(imageUrlUtil.isNormalizedNewsUrl(ndfsUrl)).isFalse();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(ndfsUrl)).isTrue();
    }

    @Test
    @DisplayName("应该处理包含端口号的 URL")
    void shouldHandleUrlsWithPort() {
        // given
        String newsUrlWithPort = "https://example.com:8080/news_image.jpg";
        String ndfsUrlWithPort = "https://storage.example.com:9000/300176_file.png";

        // when & then
        assertThat(imageUrlUtil.isNormalizedNewsUrl(newsUrlWithPort)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(ndfsUrlWithPort)).isTrue();
    }

    @Test
    @DisplayName("应该处理包含子域名的 URL")
    void shouldHandleUrlsWithSubdomain() {
        // given
        String newsUrl = "https://cdn.news.example.com/news_article_2024.jpg";
        String ndfsUrl = "https://storage.files.example.com/300176_data_file.png";

        // when & then
        assertThat(imageUrlUtil.isNormalizedNewsUrl(newsUrl)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(ndfsUrl)).isTrue();
    }

    @Test
    @DisplayName("应该处理包含特殊字符的文件名")
    void shouldHandleFilenamesWithSpecialCharacters() {
        // given
        String newsUrlWithDash = "https://example.com/news_article-2024-01-10.jpg";
        String ndfsUrlWithUnderscore = "https://example.com/300176_file_name_test.png";

        // when & then
        assertThat(imageUrlUtil.isNormalizedNewsUrl(newsUrlWithDash)).isTrue();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(ndfsUrlWithUnderscore)).isTrue();
    }

    @Test
    @DisplayName("应该拒绝包含查询参数的 URL")
    void shouldRejectUrlsWithQueryParameters() {
        // given
        String newsUrlWithQuery = "https://example.com/news_article.jpg?size=large";
        String ndfsUrlWithQuery = "https://example.com/300176_file.png?v=1";

        // when & then
        assertThat(imageUrlUtil.isNormalizedNewsUrl(newsUrlWithQuery)).isFalse();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(ndfsUrlWithQuery)).isFalse();
    }

    @Test
    @DisplayName("应该拒绝包含片段标识符的 URL")
    void shouldRejectUrlsWithFragment() {
        // given
        String newsUrlWithFragment = "https://example.com/news_article.jpg#section1";
        String ndfsUrlWithFragment = "https://example.com/300176_file.png#top";

        // when & then
        assertThat(imageUrlUtil.isNormalizedNewsUrl(newsUrlWithFragment)).isFalse();
        assertThat(imageUrlUtil.isNormalizedNDFSUrl(ndfsUrlWithFragment)).isFalse();
    }

    @Test
    @DisplayName("应该处理大小写混合的文件扩展名")
    void shouldHandleMixedCaseExtensions() {
        // given
        String newsUrlUpperExt = "https://example.com/news_article.JPG";
        String ndfsUrlMixedExt = "https://example.com/300176_file.PnG";

        // when
        boolean newsResult = imageUrlUtil.isNormalizedNewsUrl(newsUrlUpperExt);
        boolean ndfsResult = imageUrlUtil.isNormalizedNDFSUrl(ndfsUrlMixedExt);

        // then
        assertThat(newsResult).isTrue();
        assertThat(ndfsResult).isTrue();
    }
}
