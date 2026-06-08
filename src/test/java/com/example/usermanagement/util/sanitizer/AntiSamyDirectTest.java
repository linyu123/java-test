package com.example.usermanagement.util.sanitizer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.owasp.validator.html.AntiSamy;
import org.owasp.validator.html.CleanResults;
import org.owasp.validator.html.Policy;
import org.testcontainers.shaded.org.apache.commons.lang3.StringEscapeUtils;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * 直接测试 AntiSamy 的行为（不依赖 Spring 容器）
 */
@DisplayName("AntiSamy 直接测试（独立）")
class AntiSamyDirectTest {

    private Policy policy;
    private AntiSamy antiSamy;

    @BeforeEach
    void setUp() throws Exception {
        // 加载自定义策略文件
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("antisamy.xml")) {

            if (is == null) {
                throw new RuntimeException("antisamy.xml not found in classpath");
            }

            policy = Policy.getInstance(is);
            antiSamy = new AntiSamy();

            System.out.println("✅ AntiSamy 策略文件加载成功");
        }
    }

    @Test
    @DisplayName("应该输出HTML5格式（验证 useXHTML=false）")
    void shouldOutputHtml5Format() throws Exception {
        // given - 包含内容的标签
        String input = "<div class=\"h5img\">内容</div>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("useXHTML 指令: " + policy.getDirective("useXHTML"));

        assertThat(output)
                .isEqualTo("<div class=\"h5img\">内容</div>")
                .doesNotContain(" />");  // 验证非 XHTML 格式，不使用自闭合标签
    }

    @Test
    @DisplayName("应该保留包含占位符的空标签")
    void shouldPreserveEmptyTagsWithPlaceholder() throws Exception {
        // given - 包含零宽空格的空标签
        String input = "<div class=\"h5img\">\u200B</div>";  // U+200B 零宽空格

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: <div class=\"h5img\">\\u200B</div>");
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .contains("<div class=\"h5img\">")  // 保留标签
                .contains("</div>");
    }

    @Test
    @DisplayName("应该保留包含&nbsp;的空标签")
    void shouldPreserveEmptyTagsWithNbsp() throws Exception {
        // given - 包含非断空格的空标签
        String input = "<div class=\"h5img\">&nbsp;</div>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .contains("<div class=\"h5img\">")  // 保留标签
                .contains("</div>");
    }

    @Test
    @DisplayName("空标签会被保留（因为 antisamy.xml 配置了 allowed-empty-tags）")
    void shouldPreserveEmptyTags() throws Exception {
        // given - 完全为空的标签
        String input = "<div class=\"h5img\" ></div>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: '" + output + "'");
        System.out.println("错误数: " + results.getNumberOfErrors());

        if (results.getNumberOfErrors() > 0) {
            System.out.println("错误信息:");
            results.getErrorMessages().forEach(msg -> System.out.println("  - " + msg));
        }

        // antisamy.xml 配置了 <allowed-empty-tags>，因此空标签会被保留
        assertThat(output)
                .isNotEmpty()
                .contains("<div")
                .contains("</div>");
        assertThat(results.getNumberOfErrors()).isEqualTo(0);
    }

    @Test
    @DisplayName("测试有内容的标签")
    void shouldHandleTagsWithContent() throws Exception {
        // given
        String input = "<div class=\"h5img\">内容</div>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .contains("<div class=\"h5img\">内容</div>");
    }

    @Test
    @DisplayName("应该保留普通文本（无HTML标签）")
    void shouldPreservePlainText() throws Exception {
        // given - 纯文本
        String input = "这是一段普通文本，没有任何HTML标签";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .isEqualTo(input)
                .doesNotContain("<")
                .doesNotContain(">");
    }

    @Test
    @DisplayName("应该保留包含@符号的文本")
    void shouldPreserveTextWithAtSymbol() throws Exception {
        // given - 包含@符号的文本（邮箱、用户名等）
        String input = "联系我：user@example.com 或 @张三";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .contains("user@example.com")
                .contains("@张三");
    }

    @Test
    @DisplayName("应该保留包含#符号的文本")
    void shouldPreserveTextWithHashSymbol() throws Exception {
        // given - 包含#符号的文本（话题、标签等）
        String input = "热门话题：#技术分享# #Java学习# #AntiSamy#";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .contains("#技术分享#")
                .contains("#Java学习#")
                .contains("#AntiSamy#");
    }

    @Test
    @DisplayName("应该保留包含表情符号的文本")
    void shouldPreserveTextWithEmojis() throws Exception {
        // given - 包含各种表情符号的文本
        String input = "今天天气真好😊 我很开心🎉 加油💪 点赞👍 爱心❤️";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .contains("😊")
                .contains("🎉")
                .contains("💪")
                .contains("👍")
                .contains("❤️");
    }

    @Test
    @DisplayName("应该保留包含特殊字符的文本")
    void shouldPreserveTextWithSpecialCharacters() throws Exception {
        // given - 包含各种特殊字符
        String input = "特殊字符测试：!@#$%^&*()_+-=[]{}|;':,.<>?/~`";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .contains("!")
                .contains("@")
                .contains("#")
                .contains("$")
                .contains("%")
                .contains("&")
                .contains("*")
                .contains("_")
                .contains("+")
                .contains("-");
    }

    @Test
    @DisplayName("应该正确转义HTML实体字符")
    void shouldEscapeHtmlEntities() throws Exception {
        // given - 包含需要转义的字符
        String input = "HTML实体：< > & \" ' \r \n \t ";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入==============: " + input);
        System.out.println("输出: " + output);
        System.out.println("输出（原始）: " + output.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\""));
        System.out.println("-============="  +  input );
        // AntiSamy 会转义这些特殊字符以防止XSS攻击
        // 这是核心安全机制，通常不应禁用
        assertThat(output)
                .contains("HTML实体：")
                .contains("&lt;")   // < 被转义为 &lt;
                .contains("&gt;")   // > 被转义为 &gt;
                .contains("&amp;");  // & 被转义为 &amp;

        output = StringEscapeUtils.unescapeHtml4(output);

        assertThat(output).isEqualTo(input);

    }

    @Test
    @DisplayName("应该保留中英文混合文本")
    void shouldPreserveMixedLanguageText() throws Exception {
        // given - 中英文混合
        String input = "Hello 你好 World 世界 Java开发 Spring框架";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .isEqualTo(input)
                .contains("Hello")
                .contains("你好")
                .contains("World")
                .contains("世界");
    }

    @Test
    @DisplayName("应该保留包含数字和标点的文本")
    void shouldPreserveTextWithNumbersAndPunctuation() throws Exception {
        // given - 包含数字、小数、日期、价格等
        String input = "价格：¥99.99，日期：2024-01-12，电话：+86-138-0000-0000，时间：15:30:45";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .contains("¥99.99")
                .contains("2024-01-12")
                .contains("+86-138-0000-0000")
                .contains("15:30:45");
    }

    @Test
    @DisplayName("应该保留复杂文本组合（特殊字符+表情+@+#）")
    void shouldPreserveComplexTextCombination() throws Exception {
        // given - 复杂文本组合
        String input = "嗨！@小明 今天去 #咖啡馆# 喝咖啡☕️，价格才$5.99！真棒👍😊 联系方式：user@example.com 电话：+1-234-5678";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        assertThat(output)
                .contains("@小明")
                .contains("#咖啡馆#")
                .contains("☕️")
                .contains("$5.99")
                .contains("👍")
                .contains("😊")
                .contains("user@example.com")
                .contains("+1-234-5678");
    }

    @Test
    @DisplayName("应该保留多行文本格式")
    void shouldPreserveMultilineText() throws Exception {
        // given - 多行文本
        String input = "第一行\n第二行\n第三行";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input.replace("\n", "\\n"));
        System.out.println("输出: " + output.replace("\n", "\\n"));

        assertThat(output)
                .contains("第一行")
                .contains("第二行")
                .contains("第三行");
    }

    // ========== XSS 攻击防护测试 ==========

    @Test
    @DisplayName("应该过滤包含script标签的XSS攻击")
    void shouldFilterScriptTagXss() throws Exception {
        // given - 包含恶意script标签
        String input = "这是正常文本<script>alert('XSS')</script>后续内容";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("<script>")
                .doesNotContain("</script>")
                .doesNotContain("alert")
                .contains("这是正常文本")
                .contains("后续内容");
        assertThat(results.getNumberOfErrors()).isGreaterThan(0);
    }

    @Test
    @DisplayName("应该过滤包含img标签onerror事件的XSS攻击")
    void shouldFilterImgOnerrorXss() throws Exception {
        // given - 包含恶意img标签onerror事件
        String input = "查看图片：<img src='invalid.jpg' onerror='alert(\"XSS\")'>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("onerror")
                .doesNotContain("alert")
                .contains("查看图片：");
    }

    @Test
    @DisplayName("应该过滤包含iframe标签的XSS攻击")
    void shouldFilterIframeXss() throws Exception {
        // given - 包含恶意iframe标签
        String input = "正常内容<iframe src='http://evil.com'></iframe>继续内容";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("<iframe")
                .doesNotContain("</iframe>")
                .contains("正常内容")
                .contains("继续内容");
    }

    @Test
    @DisplayName("应该过滤包含onclick事件的XSS攻击")
    void shouldFilterOnclickXss() throws Exception {
        // given - 包含恶意onclick事件
        String input = "点击这里：<a href='#' onclick='alert(\"XSS\")'>链接</a>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("onclick")
                .doesNotContain("alert");
    }

    @Test
    @DisplayName("应该过滤包含javascript协议的XSS攻击")
    void shouldFilterJavascriptProtocolXss() throws Exception {
        // given - 包含javascript:协议
        String input = "点击：<a href='javascript:alert(\"XSS\")'>恶意链接</a>正常文本";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("javascript:")
                .doesNotContain("alert")
                .contains("点击：")
                .contains("正常文本");
    }

    @Test
    @DisplayName("应该过滤包含style标签的XSS攻击")
    void shouldFilterStyleTagXss() throws Exception {
        // given - 包含恶意style标签
        String input = "<style>body{background:url('javascript:alert(1)')}</style>文本内容";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("javascript:")
                .contains("文本内容");
    }

    @Test
    @DisplayName("应该过滤包含svg标签的XSS攻击")
    void shouldFilterSvgXss() throws Exception {
        // given - 包含恶意svg标签
        String input = "<svg onload='alert(\"XSS\")'>文本";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("<svg")
                .doesNotContain("onload")
                .doesNotContain("alert");
    }

    @Test
    @DisplayName("应该过滤包含data协议的XSS攻击")
    void shouldFilterDataProtocolXss() throws Exception {
        // given - 包含data:协议
        String input = "<img src='data:text/html,<script>alert(\"XSS\")</script>'>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("data:text/html")
                .doesNotContain("<script>")
                .doesNotContain("alert");
    }

    @Test
    @DisplayName("应该过滤HTML实体编码的XSS攻击")
    void shouldFilterHtmlEntityEncodedXss() throws Exception {
        // given - 使用HTML实体编码的XSS攻击
        String input = "<img src=x onerror=&#97;&#108;&#101;&#114;&#116;&#40;&#49;&#41;>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("onerror")
                .doesNotContain("alert");
    }

    @Test
    @DisplayName("应该过滤包含多个XSS攻击向量的混合攻击")
    void shouldFilterMixedXssAttacks() throws Exception {
        // given - 混合多种XSS攻击
        String input = "正常文本<script>alert(1)</script>" +
                       "<img src=x onerror=alert(2)>" +
                       "<a href='javascript:alert(3)'>链接</a>" +
                       "<iframe src='evil.com'></iframe>" +
                       "后续正常内容";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("<script>")
                .doesNotContain("onerror")
                .doesNotContain("javascript:")
                .doesNotContain("<iframe")
                .doesNotContain("alert")
                .contains("正常文本")
                .contains("后续正常内容");
        assertThat(results.getNumberOfErrors()).isGreaterThan(0);
    }

    @Test
    @DisplayName("应该过滤大小写混淆的XSS攻击")
    void shouldFilterCaseMixedXss() throws Exception {
        // given - 大小写混淆的XSS攻击
        String input = "<ScRiPt>alert('XSS')</sCrIpT><IMG SRC=x OnErRoR=alert(1)>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContainIgnoringCase("<script>")
                .doesNotContainIgnoringCase("onerror")
                .doesNotContain("alert");
    }

    @Test
    @DisplayName("应该过滤包含表达式注入的XSS攻击")
    void shouldFilterExpressionInjectionXss() throws Exception {
        // given - CSS表达式注入
        String input = "<div style='width:expression(alert(\"XSS\"))'>内容</div>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        assertThat(output)
                .doesNotContain("expression")
                .doesNotContain("alert");
    }

    @Test
    @DisplayName("应该保留安全的HTML标签并过滤XSS")
    void shouldPreserveSafeHtmlAndFilterXss() throws Exception {
        // given - 混合安全和恶意内容
        String input = "<p>段落文本</p><script>alert('XSS')</script><b>粗体</b><img src=x onerror=alert(1)>";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);
        System.out.println("错误数: " + results.getNumberOfErrors());

        // 保留安全标签
        assertThat(output)
                .contains("<p>")
                .contains("段落文本")
                .contains("</p>")
                .contains("<b>")
                .contains("粗体")
                .contains("</b>");

        // 过滤恶意内容
        assertThat(output)
                .doesNotContain("<script>")
                .doesNotContain("onerror")
                .doesNotContain("alert");
    }


    @Test
    @DisplayName("应该过滤包含表达式注入的XSS攻击")
    void shouldFilterExpressionInjection() throws Exception {
        // given - CSS表达式注入
        String input = "1、新建帖子+二次编辑帖子 \r\n" +
                "2、选择图片A+B，删除图片A，上传图片C——图片输入框内展示的是B+C \r\n" +
                "3、但是在帖子详情页展示的图片是A+C";

        // when
        CleanResults results = antiSamy.scan(input, policy);
        String output = results.getCleanHTML();

        // then
        System.out.println("输入: " + input);
        System.out.println("输出: " + output);

        System.out.println("错误数: " + results.getNumberOfErrors());


        output = StringEscapeUtils.unescapeHtml4(output);

        assertThat(output.length())
                .isEqualTo(input.length());

//        assertThat(output)
//                .isEqualTo(input)
//                .doesNotContain("expression")
//                .doesNotContain("alert");
    }
}
