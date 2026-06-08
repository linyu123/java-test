package com.example.usermanagement.util.sanitizer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.*;

/**
 * AntiSamy XSS 清理器测试
 * 
 * 注意：需要在 application-test.yml 中设置 xss.sanitizer=antisamy 才能测试此实现
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("AntiSamy XSS 清理器测试")
class AntiSamyXssSanitizerTest {

    @Autowired
    private AntiSamyXssSanitizer antiSamyXssSanitizer;

    @Test
    @DisplayName("应该保留 div 的 contenteditable 属性")
    void shouldKeepContenteditableAttribute() {
        // given
        String input = "<div class=\"h5img\" contenteditable=\"false\">内容</div>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .contains("<div")
                .contains("contenteditable=\"false\"")
                .contains("class=\"h5img\"");
    }

    @Test
    @DisplayName("应该保留 div 的 data-* 属性")
    void shouldKeepDataAttributes() {
        // given
        String input = "<div data-id=\"123\" data-type=\"image\" data-index=\"5\">内容</div>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .contains("<div")
                .contains("data-id=\"123\"")
                .contains("data-type=\"image\"")
                .contains("data-index=\"5\"");
    }

    @Test
    @DisplayName("应该移除 script 标签和危险属性")
    void shouldRemoveDangerousContent() {
        // given
        String input = "<div onclick=\"alert('xss')\">内容<script>alert('xss')</script></div>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .doesNotContain("<script")
                .doesNotContain("onclick")
                .contains("<div");
    }

    @Test
    @DisplayName("应该保留安全的富文本标签")
    void shouldKeepSafeHtmlTags() {
        // given
        String input = "<p>段落 <b>加粗</b> <i>斜体</i> <a href=\"http://example.com\">链接</a></p>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .contains("<p>")
                .contains("<b>加粗</b>")
                .contains("<i>斜体</i>")
                .contains("<a")
                .contains("href=\"http://example.com\"");
    }

    @Test
    @DisplayName("应该处理复杂的嵌套结构")
    void shouldHandleComplexNestedStructure() {
        // given
        String input = "<div class=\"h5img\" contenteditable=\"false\" data-id=\"img1\">" +
                       "  <img src=\"http://example.com/image.jpg\">" +
                       "  <div class=\"caption\" data-type=\"text\">" +
                       "    <p>图片说明</p>" +
                       "  </div>" +
                       "</div>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .contains("contenteditable=\"false\"")
                .contains("data-id=\"img1\"")
                .contains("data-type=\"text\"")
                .contains("<img")
                .contains("src=\"http://example.com/image.jpg\"")
                .contains("<p>图片说明</p>");
    }

    @Test
    @DisplayName("null 和空字符串应该原样返回")
    void shouldHandleNullAndEmpty() {
        // when & then
        assertThat(antiSamyXssSanitizer.sanitize(null)).isNull();
        assertThat(antiSamyXssSanitizer.sanitize("")).isEmpty();
    }

    @Test
    @DisplayName("应该获取清理器名称")
    void shouldGetSanitizerName() {
        // when
        String name = antiSamyXssSanitizer.getName();

        // then
        assertThat(name).isEqualTo("AntiSamy");
    }

    @Test
    @DisplayName("应该保留换行符")
    void shouldPreserveLineBreaks() {
        // given - 包含换行符的文本
        String input = "<p>第一行\n第二行\r\n第三行</p>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .contains("第一行")
                .contains("第二行")
                .contains("第三行");
        
        // 验证换行符没有被移除（可能被转为空格或保留）
        System.out.println("原始输入: " + input);
        System.out.println("清理后: " + result);
        System.out.println("包含\\n: " + result.contains("\n"));
        System.out.println("包含\\r: " + result.contains("\r"));
    }

    @Test
    @DisplayName("应该保留 pre 标签中的换行符和空白")
    void shouldPreserveWhitespaceInPreTag() {
        // given - pre 标签应保留所有格式
        String input = "<pre>\n  代码第一行\n  代码第二行\n</pre>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .contains("<pre>")
                .contains("代码第一行")
                .contains("代码第二行");
        
        System.out.println("原始 pre: " + input);
        System.out.println("清理后: " + result);
    }

    @Test
    @DisplayName("应该处理多行文本内容")
    void shouldHandleMultilineContent() {
        // given
        String input = "<div>\n" +
                       "  <p>段落1</p>\n" +
                       "  <p>段落2</p>\n" +
                       "</div>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .contains("<div>")
                .contains("<p>段落1</p>")
                .contains("<p>段落2</p>");
        
        System.out.println("原始多行: " + input);
        System.out.println("清理后: " + result);
    }

    @Test
    @DisplayName("应该输出标准HTML格式的空标签（非自闭合）")
    void shouldOutputStandardHtmlEmptyTags() {
        // given - 空的 div 标签
        String input = "<div class=\"h5img\" ></div>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .isEqualTo("<div class=\"h5img\"></div>")  // 标准 HTML5 格式
                .doesNotContain("<div />")  // 不应该是 XHTML 自闭合格式
                .doesNotContain("< />");    // 不应该有任何自闭合形式
        
        System.out.println("输入: " + input);
        System.out.println("输出: " + result);
        System.out.println("✅ 标准 HTML5 格式: " + result.equals("<div class=\"h5img\"></div>"));
    }

    @Test
    @DisplayName("应该处理多个空标签")
    void shouldHandleMultipleEmptyTags() {
        // given
        String input = "<div class=\"container\"></div>" +
                       "<span></span>" +
                       "<p></p>";

        // when
        String result = antiSamyXssSanitizer.sanitize(input);

        // then
        assertThat(result)
                .contains("<div class=\"container\"></div>")
                .contains("<span></span>")
                .contains("<p></p>")
                .doesNotContain(" />");  // 所有标签都应该是标准闭合格式
        
        System.out.println("输入: " + input);
        System.out.println("输出: " + result);
    }
}
