package com.example.usermanagement.util.sanitizer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

/**
 * JsoupXssSanitizer.sanitize() 方法详细单元测试
 * 
 * 测试目标：验证 Jsoup 清理器的 HTML 清理功能
 * - 安全标签的保留
 * - 危险标签和属性的移除
 * - 边界条件处理
 * - 特殊属性支持（class, style, contenteditable）
 */
@DisplayName("JsoupXssSanitizer.sanitize() 方法测试")
class JsoupXssSanitizerTest {

    private JsoupXssSanitizer sanitizer;

    @BeforeEach
    void setUp() {
        sanitizer = new JsoupXssSanitizer();
    }

    @Nested
    @DisplayName("边界条件测试")
    class BoundaryConditions {

        @Test
        @DisplayName("应该正确处理 null 值")
        void shouldHandleNullValue() {
            // when
            String result = sanitizer.sanitize(null);

            // then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("应该正确处理空字符串")
        void shouldHandleEmptyString() {
            // given
            String emptyHtml = "";

            // when
            String result = sanitizer.sanitize(emptyHtml);

            // then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("应该正确处理只包含空白的字符串")
        void shouldHandleWhitespaceOnlyString() {
            // given
            String whitespaceHtml = "   \t\n  ";

            // when
            String result = sanitizer.sanitize(whitespaceHtml);

            // then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("应该正确处理纯文本（无标签）")
        void shouldHandlePlainText() {
            // given
            String plainText = "这是一段纯文本，没有任何HTML标签";

            // when
            String result = sanitizer.sanitize(plainText);

            // then
            assertThat(result).isEqualTo(plainText);
        }
    }

    @Nested
    @DisplayName("安全标签保留测试")
    class SafeTagsPreservation {

        @Test
        @DisplayName("应该保留基本文本格式化标签")
        void shouldPreserveBasicFormattingTags() {
            // given
            String html = "<p>段落 <b>加粗</b> <i>斜体</i> <u>下划线</u> <strong>强调</strong> <em>着重</em></p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>")
                    .contains("<b>加粗</b>")
                    .contains("<i>斜体</i>")
                    .contains("<u>下划线</u>")
                    .contains("<strong>强调</strong>")
                    .contains("<em>着重</em>");
        }

        @Test
        @DisplayName("应该保留标题标签 h1-h6")
        void shouldPreserveHeadingTags() {
            // given
            String html = "<h1>标题1</h1><h2>标题2</h2><h3>标题3</h3><h4>标题4</h4><h5>标题5</h5><h6>标题6</h6>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<h1>标题1</h1>")
                    .contains("<h2>标题2</h2>")
                    .contains("<h3>标题3</h3>")
                    .contains("<h4>标题4</h4>")
                    .contains("<h5>标题5</h5>")
                    .contains("<h6>标题6</h6>");
        }

        @Test
        @DisplayName("应该保留列表标签")
        void shouldPreserveListTags() {
            // given
            String html = "<ul><li>项目1</li><li>项目2</li></ul><ol><li>有序1</li><li>有序2</li></ol>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<ul>")
                    .contains("<li>项目1</li>")
                    .contains("</ul>")
                    .contains("<ol>")
                    .contains("<li>有序1</li>")
                    .contains("</ol>");
        }

        @Test
        @DisplayName("应该保留链接标签及 href 属性")
        void shouldPreserveLinkTags() {
            // given
            String html = "<a href=\"https://example.com\">链接文本</a>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<a")
                    .contains("href=\"https://example.com\"")
                    .contains("链接文本</a>");
        }

        @Test
        @DisplayName("应该保留图片标签及 src、alt 属性")
        void shouldPreserveImageTags() {
            // given
            String html = "<img src=\"https://example.com/image.jpg\" alt=\"图片描述\">";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<img")
                    .contains("src=\"https://example.com/image.jpg\"")
                    .contains("alt=\"图片描述\"");
        }

        @Test
        @DisplayName("应该保留表格标签")
        void shouldPreserveTableTags() {
            // given
            String html = "<table><thead><tr><th>表头</th></tr></thead><tbody><tr><td>单元格</td></tr></tbody></table>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<table>")
                    .contains("<thead>")
                    .contains("<tr>")
                    .contains("<th>表头</th>")
                    .contains("<tbody>")
                    .contains("<td>单元格</td>");
        }

        @Test
        @DisplayName("应该保留 div 和 span 标签")
        void shouldPreserveDivAndSpanTags() {
            // given
            String html = "<div>这是一个div</div><span>这是一个span</span>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<div>")
                    .contains("这是一个div")
                    .contains("</div>")
                    .contains("<span>这是一个span</span>");
        }

        @Test
        @DisplayName("应该保留代码块标签")
        void shouldPreserveCodeTags() {
            // given
            String html = "<code>代码片段</code><pre>预格式化文本</pre>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<code>代码片段</code>")
                    .contains("<pre>预格式化文本</pre>");
        }

        @Test
        @DisplayName("应该保留引用标签")
        void shouldPreserveQuoteTags() {
            // given
            String html = "<blockquote>这是一段引用</blockquote><q>短引用</q><cite>引用来源</cite>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<blockquote>")
                    .contains("这是一段引用")
                    .contains("</blockquote>")
                    .contains("<q>短引用</q>")
                    .contains("<cite>引用来源</cite>");
        }
    }

    @Nested
    @DisplayName("危险标签和属性移除测试")
    class DangerousContentRemoval {

        @Test
        @DisplayName("应该移除 script 标签及其内容")
        void shouldRemoveScriptTags() {
            // given
            String html = "<p>正常内容</p><script>alert('XSS');</script><p>更多内容</p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>正常内容</p>")
                    .contains("<p>更多内容</p>")
                    .doesNotContain("<script>")
                    .doesNotContain("alert");
        }

        @Test
        @DisplayName("应该移除 iframe 标签")
        void shouldRemoveIframeTags() {
            // given
            String html = "<p>内容</p><iframe src=\"evil.com\"></iframe>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>内容</p>")
                    .doesNotContain("<iframe")
                    .doesNotContain("evil.com");
        }

        @Test
        @DisplayName("应该移除 onclick 等事件处理属性")
        void shouldRemoveEventHandlerAttributes() {
            // given
            String html = "<div onclick=\"alert('XSS')\">点击我</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<div>")
                    .contains("点击我")
                    .contains("</div>")
                    .doesNotContain("onclick")
                    .doesNotContain("alert");
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "onclick",
                "onload",
                "onerror",
                "onmouseover",
                "onfocus",
                "onblur",
                "onkeydown",
                "onchange"
        })
        @DisplayName("应该移除各种事件监听器属性")
        void shouldRemoveAllEventListeners(String eventAttribute) {
            // given
            String html = String.format("<div %s=\"maliciousCode()\">内容</div>", eventAttribute);

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<div>")
                    .contains("内容")
                    .contains("</div>")
                    .doesNotContain(eventAttribute);
        }

        @Test
        @DisplayName("应该移除 javascript: 协议的链接")
        void shouldRemoveJavascriptProtocol() {
            // given
            String html = "<a href=\"javascript:alert('XSS')\">恶意链接</a>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .doesNotContain("javascript:")
                    .doesNotContain("alert");
        }

        @Test
        @DisplayName("应该移除 style 标签")
        void shouldRemoveStyleTags() {
            // given
            String html = "<style>body { background: red; }</style><p>内容</p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>内容</p>")
                    .doesNotContain("<style>");
        }

        @Test
        @DisplayName("应该移除 object 和 embed 标签")
        void shouldRemoveObjectAndEmbedTags() {
            // given
            String html = "<object data=\"evil.swf\"></object><embed src=\"evil.swf\">";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .doesNotContain("<object")
                    .doesNotContain("<embed");
        }

        @Test
        @DisplayName("应该移除 base 标签")
        void shouldRemoveBaseTags() {
            // given
            String html = "<base href=\"http://evil.com/\"><p>内容</p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>内容</p>")
                    .doesNotContain("<base");
        }
    }

    @Nested
    @DisplayName("自定义属性支持测试")
    class CustomAttributesSupport {

        @Test
        @DisplayName("应该保留所有标签的 class 属性")
        void shouldPreserveClassAttributeOnAllTags() {
            // given
            String html = "<div class=\"container\">内容</div>" +
                          "<p class=\"text-primary\">段落</p>" +
                          "<span class=\"badge\">标签</span>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("class=\"container\"")
                    .contains("class=\"text-primary\"")
                    .contains("class=\"badge\"");
        }

        @Test
        @DisplayName("应该保留所有标签的 style 属性")
        void shouldPreserveStyleAttributeOnAllTags() {
            // given
            String html = "<div style=\"color: red;\">红色文本</div>" +
                          "<p style=\"font-size: 16px;\">段落</p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("style=\"color: red;\"")
                    .contains("style=\"font-size: 16px;\"");
        }

        @Test
        @DisplayName("应该保留 div 标签的 contenteditable 属性")
        void shouldPreserveContenteditableAttributeOnDiv() {
            // given
            String html = "<div class=\"h5img\" contenteditable=\"false\">不可编辑的内容</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<div")
                    .contains("class=\"h5img\"")
                    .contains("contenteditable=\"false\"")
                    .contains("不可编辑的内容");
        }

        @Test
        @DisplayName("应该保留 contenteditable=true 的 div")
        void shouldPreserveContenteditableTrue() {
            // given
            String html = "<div contenteditable=\"true\">可编辑内容</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("contenteditable=\"true\"");
        }

        @Test
        @DisplayName("应该同时保留 class、style 和 contenteditable 属性")
        void shouldPreserveMultipleAttributes() {
            // given
            String html = "<div class=\"editor\" style=\"border: 1px solid;\" contenteditable=\"false\">内容</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("class=\"editor\"")
                    .contains("style=\"border: 1px solid;\"")
                    .contains("contenteditable=\"false\"");
        }
    }

    @Nested
    @DisplayName("复杂 HTML 结构测试")
    class ComplexHtmlStructures {

        @Test
        @DisplayName("应该正确处理嵌套标签结构")
        void shouldHandleNestedTags() {
            // given
            String html = "<div class=\"container\">" +
                          "  <div class=\"row\">" +
                          "    <div class=\"col\">" +
                          "      <p><b>嵌套内容</b></p>" +
                          "    </div>" +
                          "  </div>" +
                          "</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<div class=\"container\">")
                    .contains("<div class=\"row\">")
                    .contains("<div class=\"col\">")
                    .contains("<p><b>嵌套内容</b></p>");
        }

        @Test
        @DisplayName("应该正确处理混合安全和危险标签")
        void shouldHandleMixedSafeAndDangerousTags() {
            // given
            String html = "<div>" +
                          "  <p>安全内容</p>" +
                          "  <script>alert('XSS');</script>" +
                          "  <p>更多内容</p>" +
                          "</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<div>")
                    .contains("<p>安全内容</p>")
                    .contains("<p>更多内容</p>")
                    .doesNotContain("<script>");
        }

        @Test
        @DisplayName("应该正确处理富文本编辑器的典型内容")
        void shouldHandleRichTextEditorContent() {
            // given
            String html = "<h2>文章标题</h2>" +
                          "<p>这是第一段，包含<b>加粗</b>和<i>斜体</i>文本。</p>" +
                          "<ul>" +
                          "  <li>列表项1</li>" +
                          "  <li>列表项2</li>" +
                          "</ul>" +
                          "<blockquote>这是一段引用</blockquote>" +
                          "<p>包含<a href=\"https://example.com\">链接</a>的段落。</p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<h2>文章标题</h2>")
                    .contains("<b>加粗</b>")
                    .contains("<i>斜体</i>")
                    .contains("<ul>")
                    .contains("<li>列表项1</li>")
                    .contains("<blockquote>")
                    .contains("这是一段引用")
                    .contains("</blockquote>")
                    .contains("href=\"https://example.com\"");
        }

        @Test
        @DisplayName("应该正确处理包含图片的富文本")
        void shouldHandleRichTextWithImages() {
            // given
            String html = "<div class=\"article\">" +
                          "  <p>文章内容</p>" +
                          "  <div class=\"h5img\" contenteditable=\"false\">" +
                          "    <img src=\"https://cdn.example.com/news_image.jpg\" alt=\"新闻图片\">" +
                          "  </div>" +
                          "  <p>更多内容</p>" +
                          "</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<div class=\"article\">")
                    .contains("<div class=\"h5img\"")
                    .contains("contenteditable=\"false\"")
                    .contains("<img")
                    .contains("src=\"https://cdn.example.com/news_image.jpg\"")
                    .contains("alt=\"新闻图片\"");
        }
    }

    @Nested
    @DisplayName("XSS 攻击向量测试")
    class XssAttackVectors {

        @Test
        @DisplayName("应该防御基于 script 标签的 XSS")
        void shouldDefendAgainstScriptBasedXss() {
            // given
            String html = "<script>document.cookie</script>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .doesNotContain("<script>")
                    .doesNotContain("document.cookie");
        }

        @Test
        @DisplayName("应该防御基于事件处理器的 XSS")
        void shouldDefendAgainstEventHandlerXss() {
            // given
            String html = "<img src=x onerror=\"alert('XSS')\">";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .doesNotContain("onerror")
                    .doesNotContain("alert");
        }

        @Test
        @DisplayName("应该防御基于 javascript: 伪协议的 XSS")
        void shouldDefendAgainstJavascriptProtocolXss() {
            // given
            String html = "<a href=\"javascript:void(document.cookie)\">点击</a>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .doesNotContain("javascript:")
                    .doesNotContain("document.cookie");
        }

        @Test
        @DisplayName("应该防御 data: URL 的 XSS")
        void shouldDefendAgainstDataUrlXss() {
            // given
            String html = "<a href=\"data:text/html,<script>alert('XSS')</script>\">链接</a>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .doesNotContain("data:text/html")
                    .doesNotContain("<script>");
        }

        @Test
        @DisplayName("应该防御 SVG 中的 XSS")
        void shouldDefendAgainstSvgXss() {
            // given
            String html = "<svg/onload=alert('XSS')>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .doesNotContain("<svg")
                    .doesNotContain("onload")
                    .doesNotContain("alert");
        }

        @Test
        @DisplayName("应该防御 HTML 实体编码的 XSS")
        void shouldDefendAgainstHtmlEntityEncodedXss() {
            // given
            String html = "<img src=x onerror=\"&#97;&#108;&#101;&#114;&#116;&#40;&#39;&#88;&#83;&#83;&#39;&#41;\">";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .doesNotContain("onerror");
        }
    }

    @Nested
    @DisplayName("特殊字符和编码测试")
    class SpecialCharactersAndEncoding {

        @Test
        @DisplayName("应该正确处理特殊 HTML 字符")
        void shouldHandleSpecialHtmlCharacters() {
            // given
            String html = "<p>特殊字符: &lt; &gt; &amp; &quot; &#39;</p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>")
                    .contains("&lt;")
                    .contains("&gt;")
                    .contains("&amp;");
        }

        @Test
        @DisplayName("应该正确处理 Unicode 字符")
        void shouldHandleUnicodeCharacters() {
            // given
            String html = "<p>Unicode: 中文 日本語 한국어 🎉 emoji</p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("中文")
                    .contains("日本語")
                    .contains("한국어")
                    .contains("🎉");
        }

        @Test
        @DisplayName("应该正确处理换行符和空白字符")
        void shouldHandleWhitespaceCharacters() {
            // given
            String html = "<p>第一行\n第二行\r\n第三行</p>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>")
                    .contains("第一行")
                    .contains("第二行")
                    .contains("第三行");
        }
    }

    @Nested
    @DisplayName("性能和边界测试")
    class PerformanceAndEdgeCases {

        @Test
        @DisplayName("应该处理超长 HTML 内容")
        void shouldHandleVeryLongHtml() {
            // given
            StringBuilder html = new StringBuilder();
            for (int i = 0; i < 1000; i++) {
                html.append("<p>段落 ").append(i).append("</p>");
            }

            // when
            String result = sanitizer.sanitize(html.toString());

            // then
            assertThat(result)
                    .contains("<p>段落 0</p>")
                    .contains("<p>段落 999</p>");
        }

        @Test
        @DisplayName("应该处理深度嵌套的标签")
        void shouldHandleDeeplyNestedTags() {
            // given
            String html = "<div><div><div><div><div><p>深层嵌套</p></div></div></div></div></div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>深层嵌套</p>");
        }

        @Test
        @DisplayName("应该处理畸形 HTML")
        void shouldHandleMalformedHtml() {
            // given
            String html = "<div><p>未闭合的标签<b>内容</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then - Jsoup 会尝试修复畸形 HTML
            assertThat(result)
                    .contains("内容")
                    .isNotNull();
        }

        @Test
        @DisplayName("应该处理只包含危险标签的内容")
        void shouldHandleOnlyDangerousTags() {
            // given
            String html = "<script>alert('XSS')</script><iframe src=\"evil.com\"></iframe>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getName() 方法测试")
    class GetNameTests {

        @Test
        @DisplayName("应该返回正确的清理器名称")
        void shouldReturnCorrectName() {
            // when
            String name = sanitizer.getName();

            // then
            assertThat(name).isEqualTo("Jsoup");
        }
    }

    @Nested
    @DisplayName("实际业务场景测试")
    class RealWorldScenarios {

        @Test
        @DisplayName("场景1：新闻文章富文本内容")
        void scenario1_NewsArticleContent() {
            // given
            String html = "<div class=\"article-content\">" +
                          "  <h1>新闻标题</h1>" +
                          "  <p class=\"intro\">导语内容...</p>" +
                          "  <div class=\"h5img\" contenteditable=\"false\">" +
                          "    <img src=\"https://cdn.example.com/news_123.jpg\" alt=\"新闻配图\">" +
                          "  </div>" +
                          "  <p>正文第一段...</p>" +
                          "  <p>正文第二段...</p>" +
                          "</div>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<h1>新闻标题</h1>")
                    .contains("class=\"intro\"")
                    .contains("class=\"h5img\"")
                    .contains("contenteditable=\"false\"")
                    .contains("<img");
        }

        @Test
        @DisplayName("场景2：用户评论内容（包含恶意代码）")
        void scenario2_UserCommentWithXss() {
            // given
            String html = "<p>这是正常评论</p>" +
                          "<script>steal_cookie();</script>" +
                          "<p onclick=\"malicious()\">点击查看</p>" +
                          "<a href=\"javascript:alert('XSS')\">钓鱼链接</a>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("<p>这是正常评论</p>")
                    .doesNotContain("<script>")
                    .doesNotContain("onclick")
                    .doesNotContain("javascript:")
                    .doesNotContain("steal_cookie")
                    .doesNotContain("malicious");
        }

        @Test
        @DisplayName("场景3：富文本编辑器输出（标准格式）")
        void scenario3_RichTextEditorOutput() {
            // given
            String html = "<h2 style=\"text-align: center;\">居中标题</h2>" +
                          "<p>包含<span style=\"color: red;\">红色文字</span>的段落</p>" +
                          "<ul>" +
                          "  <li><b>加粗列表项</b></li>" +
                          "  <li><i>斜体列表项</i></li>" +
                          "</ul>" +
                          "<table>" +
                          "  <tr><td>单元格1</td><td>单元格2</td></tr>" +
                          "</table>";

            // when
            String result = sanitizer.sanitize(html);

            // then
            assertThat(result)
                    .contains("style=\"text-align: center;\"")
                    .contains("style=\"color: red;\"")
                    .contains("<b>加粗列表项</b>")
                    .contains("<i>斜体列表项</i>")
                    .contains("<table>");
        }
    }
}
