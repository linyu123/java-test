package com.example.usermanagement.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.shaded.org.apache.commons.lang3.StringEscapeUtils;

import static org.assertj.core.api.Assertions.*;

/**
 * XssUtils 工具类测试
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("XssUtils 工具类测试")
class XssUtilsTest {

    @Autowired
    private XssUtils xssUtils;

    @Nested
    @DisplayName("sanitizeHtml 富文本清理测试")
    class SanitizeHtmlTests {

        @Test
        @DisplayName("应该移除script标签和事件属性，保留安全的HTML结构")
        void shouldRemoveScriptAndEventAttributes() {
            // given
            String input = "<p onclick=\"alert('xss')\">Hello <b>World</b><script>alert('xss')</script></p>";

            // when
            String result = XssUtils.sanitizeHtml(input);

            // then
            assertThat(result)
                    .doesNotContain("<script")
                    .doesNotContain("onclick")
                    .contains("<p>")
                    .contains("<b>World</b>");
        }

        @Test
        @DisplayName("应该保留允许的基础富文本标签")
        void shouldKeepAllowedBasicHtmlTags() {
            // given
            String input = "<p>文本 <b>加粗</b> <i>斜体</i> <a href='http://example.com'>链接</a></p>";

            // when
            String result = XssUtils.sanitizeHtml(input);

            // then
            assertThat(result)
                    .contains("<p>")
                    .contains("<b>加粗</b>")
                    .contains("<i>斜体</i>")
                    .contains("<a")
                    .contains("href=");
        }

        @Test
        @DisplayName("div.h5img 应该保留 contenteditable 属性")
        void shouldKeepContenteditableOnSpecificDiv() {
            // given
            String input = "<div class=\"h5img\" contenteditable=\"false\">\n" +
                    " <img src=\"http://e8fefd0dff0dd.cdn.sohucs.com/c_zoom,w_1080/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg\">\n" +
                    "</div>\n" +
                    "<div class=\"h5img\">\n" +
                    " <div class=\"h5img\" contenteditable=\"false\">\n" +
                    "  <img src=\"http://e8fefd0dff0dd.cdn.sohucs.com/news_e93225187ff2494d9445426ae4db55e8.jpg\">\n" +
                    " </div>\n" +
                    " <p></p>\n" +
                    "</div>\n" +
                    "<div class=\"h5img\" contenteditable=\"false\">\n" +
                    " <img src=\"http://e8fefd0dff0dd.cdn.sohucs.com/c_zoom,w_1080/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg\">\n" +
                    "</div>\n";

            // when
            String result = XssUtils.sanitizeHtml(input);
            System.out.println(result);

            String unescapeHtml4= StringEscapeUtils.unescapeHtml4(Jsoup.clean(input, "", Safelist.none(), new Document.OutputSettings().prettyPrint(false)));
            System.out.println("unescapeHtml4====" + unescapeHtml4);


            // then
            assertThat(result)
                    .contains("<div")
                    .contains("class=\"h5img\"")
                    .contains("contenteditable=\"false\"")
                    .doesNotContain("<script");
        }

        @Test
        @DisplayName("空字符串和null应该原样返回")
        void shouldReturnOriginalForNullOrEmpty() {
            // when & then
            assertThat(XssUtils.sanitizeHtml(null)).isNull();
            assertThat(XssUtils.sanitizeHtml("")).isEmpty();
        }
    }

    @Nested
    @DisplayName("sanitize 普通字符串清理测试")
    class SanitizeTests {

        @Test
        @DisplayName("sanitize 应该与 sanitizeHtml 保持一致行为")
        void sanitizeShouldDelegateToSanitizeHtml() {
            // given
            String input = "<p>Test<script>alert('xss')</script></p>";

            // when
            String htmlResult = XssUtils.sanitizeHtml(input);
            String sanitizeResult = XssUtils.sanitize(input);

            // then
            assertThat(sanitizeResult).isEqualTo(htmlResult);
        }

        @Test
        @DisplayName("普通无HTML字符串应该基本保持不变")
        void plainTextShouldRemainAlmostUnchanged() {
            // given
            String input = "这是一个普通文本，不包含任何HTML标签&脚本。";

            // when
            String result = XssUtils.sanitize(input);

            // then
            assertThat(result).contains("这是一个普通文本");
        }
    }

    @Nested
    @DisplayName("清理器信息测试")
    class SanitizerInfoTests {

        @Test
        @DisplayName("应该能获取当前清理器名称")
        void shouldGetCurrentSanitizerName() {
            // when
            String name = XssUtils.getCurrentSanitizerName();

            // then
            assertThat(name).isIn("Jsoup", "AntiSamy");
        }
    }
}
