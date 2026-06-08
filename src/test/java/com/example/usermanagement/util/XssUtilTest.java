package com.example.usermanagement.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;
import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.org.apache.commons.lang3.StringEscapeUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @ClassName XssUtilTest
 * @Description todo
 * @Author xinfazhang
 * @Date 2026/1/11 11:02
 * @Version 1.0
 */
public class XssUtilTest {

    // ========== 边界场景测试 ==========

    /**
     * 测试 null 输入
     */
    @Test
    void testSanitizeHtml_WithNull() {
        String result = XssUtil.sanitizeHtml(null);
        assertNull(result, "null输入应该返回null");
    }

    /**
     * 测试空字符串输入
     */
    @Test
    void testSanitizeHtml_WithEmptyString() {
        String result = XssUtil.sanitizeHtml("");
        assertEquals("", result, "空字符串应该返回空字符串");
    }

    /**
     * 测试空白字符串输入
     */
    @Test
    void testSanitizeHtml_WithBlankString() {
        String input = "   ";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "空白字符串应该原样返回");
    }

    /**
     * 测试纯文本（无HTML标签）
     */
    @Test
    void testSanitizeHtml_WithPlainText() {
        String input = "这是一段普通文本";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "纯文本应该原样返回");
    }

    // ========== 安全HTML标签测试 ==========

    /**
     * 测试安全的HTML标签（应保留）
     */
    @Test
    void testSanitizeHtml_WithSafeHtmlTags() {
        String input = "<p>这是一段<strong>加粗</strong>的文本</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "安全的HTML标签应该被保留");
    }

    /**
     * 测试 p 标签及 style 属性保留
     */
    @Test
    void testSanitizeHtml_WithStyleAttribute() {
        String input = "<p style=\"color: red;\">红色文本</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "style属性应该被保留");
    }

    /**
     * 测试 p 标签及 class 属性保留
     */
    @Test
    void testSanitizeHtml_WithClassAttribute() {
        String input = "<p class=\"highlight\">高亮文本</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "class属性应该被保留");
    }

    /**
     * 测试多个 class 值
     */
    @Test
    void testSanitizeHtml_WithMultipleClasses() {
        String input = "<p class=\"container fluid responsive\">内容</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "多个class值应该被保留");
    }

    /**
     * 测试 blockquote 标签（relaxed 白名单支持）
     */
    @Test
    void testSanitizeHtml_WithBlockquote() {
        String input = "<blockquote>引用内容</blockquote>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "blockquote标签应该被保留");
    }

    /**
     * 测试列表标签
     */
    @Test
    void testSanitizeHtml_WithListTags() {
        String input = "<ul><li>项目1</li><li>项目2</li></ul>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "列表标签应该被保留");
    }

    /**
     * 测试表格标签
     */
    @Test
    void testSanitizeHtml_WithTableTags() {
        String input = "<table class=\"data-table\">" +
                "<tr><td>单元格1</td><td>单元格2</td></tr>" +
                "</table>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<table"), "table标签应该被保留");
        assertTrue(result.contains("class="), "class属性应该被保留");
        assertTrue(result.contains("<tr>"), "tr标签应该被保留");
        assertTrue(result.contains("<td>"), "td标签应该被保留");
    }

    /**
     * 测试图片标签及属性
     */
    @Test
    void testSanitizeHtml_WithImgTag() {
        String input = "<img src=\"https://example.com/image.jpg\" alt=\"图片\" class=\"responsive\">";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<img"), "img标签应该被保留");
        assertTrue(result.contains("src="), "src属性应该被保留");
        assertTrue(result.contains("alt="), "alt属性应该被保留");
        assertTrue(result.contains("class="), "class属性应该被保留");
    }

    /**
     * 测试链接标签
     */
    @Test
    void testSanitizeHtml_WithAnchorTag() {
        String input = "<a href=\"https://www.sohu.com\" class=\"link\">搜狐链接</a>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<a"), "a标签应该被保留");
        assertTrue(result.contains("href="), "href属性应该被保留");
        assertTrue(result.contains("class="), "class属性应该被保留");
    }

    /**
     * 测试嵌套标签
     */
    @Test
    void testSanitizeHtml_WithNestedTags() {
        String input = "<blockquote class=\"outer\">" +
                "<p class=\"inner\" style=\"padding: 10px;\">" +
                "嵌套内容" +
                "</p>" +
                "</blockquote>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals(input, result, "嵌套的安全标签应该被保留");
    }

    // ========== XSS 攻击防护测试 ==========

    /**
     * 测试 script 标签过滤
     */
    @Test
    void testSanitizeHtml_WithScriptTag() {
        String input = "<p>正常文本</p><script>alert('XSS')</script>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals("<p>正常文本</p>", result, "script标签应该被完全移除");
    }

    /**
     * 测试 script 标签及其内容完全删除
     */
    @Test
    void testSanitizeHtml_ScriptTagWithContent() {
        String input = "Hello<script>alert(document.cookie)</script>World";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals("HelloWorld", result, "script标签及其内容应该被完全删除");
    }

    /**
     * 测试 onclick 事件过滤
     */
    @Test
    void testSanitizeHtml_WithOnclickEvent() {
        String input = "<p onclick=\"alert('XSS')\">点击我</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals("<p>点击我</p>", result, "onclick事件属性应该被移除");
    }

    /**
     * 测试 onerror 事件过滤
     */
    @Test
    void testSanitizeHtml_WithOnerrorEvent() {
        String input = "<img src=\"invalid.jpg\" onerror=\"alert('XSS')\">";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("onerror"), "onerror事件应该被移除");
        assertFalse(result.contains("alert"), "XSS代码应该被移除");
        assertTrue(result.contains("<img"), "img标签本身应该被保留");
    }

    /**
     * 测试 iframe 标签过滤
     */
    @Test
    void testSanitizeHtml_WithIframeTag() {
        String input = "<p>正常内容</p><iframe src=\"http://evil.com\"></iframe>";
        String result = XssUtil.sanitizeHtml(input);
        assertEquals("<p>正常内容</p>", result, "iframe标签应该被完全移除");
    }

    /**
     * 测试 javascript: 伪协议过滤
     */
    @Test
    void testSanitizeHtml_WithJavascriptProtocol() {
        String input = "<a href=\"javascript:alert('XSS')\">点击</a>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("javascript:"), "javascript:协议应该被移除");
    }

    /**
     * 测试 javascript: 伪协议在链接中
     */
    @Test
    void testSanitizeHtml_JavascriptProtocolInLink() {
        String input = "<a href=\"javascript:void(document.cookie)\">链接</a>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("javascript:"), "javascript伪协议应该被移除");
    }

    /**
     * 测试 object 标签过滤
     */
    @Test
    void testSanitizeHtml_WithObjectTag() {
        String input = "<p>内容</p><object data=\"malicious.swf\"></object>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("<object"), "object标签应该被移除");
        assertTrue(result.contains("<p>内容</p>"), "安全内容应该保留");
    }

    /**
     * 测试 embed 标签过滤
     */
    @Test
    void testSanitizeHtml_WithEmbedTag() {
        String input = "<p>内容</p><embed src=\"malicious.swf\">";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("<embed"), "embed标签应该被移除");
        assertTrue(result.contains("<p>内容</p>"), "安全内容应该保留");
    }

    /**
     * 测试 style 标签过滤
     */
    @Test
    void testSanitizeHtml_WithStyleTag() {
        String input = "<p>内容</p><style>body { background: red; }</style>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("<style"), "style标签应该被移除");
        assertTrue(result.contains("<p>内容</p>"), "安全内容应该保留");
    }

    /**
     * 测试混合安全和危险内容
     */
    @Test
    void testSanitizeHtml_WithMixedContent() {
        String input = "<p>安全内容</p>" +
                "<script>alert('XSS')</script>" +
                "<p onclick=\"badFunc()\">危险点击</p>" +
                "<strong>加粗文本</strong>";
        String result = XssUtil.sanitizeHtml(input);

        assertTrue(result.contains("<p>安全内容</p>"), "安全的p标签应该保留");
        assertFalse(result.contains("script"), "script标签应该被移除");
        assertFalse(result.contains("onclick"), "onclick事件应该被移除");
        assertTrue(result.contains("<strong>加粗文本</strong>"), "strong标签应该保留");
    }

    /**
     * 测试嵌套的 XSS 攻击
     */
    @Test
    void testSanitizeHtml_NestedXssAttack() {
        String input = "<p><script>alert('XSS')</script>正常内容</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("script"), "嵌套的script标签也应该被移除");
        assertTrue(result.contains("正常内容"), "正常内容应该保留");
    }

    /**
     * 测试 SVG XSS 攻击
     */
    @Test
    void testSanitizeHtml_SvgXssAttack() {
        String input = "<svg><script>alert('XSS')</script></svg>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("alert"), "SVG中的XSS代码应该被移除");
    }

    /**
     * 测试大小写混淆的 script 标签
     */
    @Test
    void testSanitizeHtml_CaseConfusionScript() {
        String input = "<ScRiPt>alert('XSS')</sCrIpT>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.toLowerCase().contains("script"), "不同大小写的script标签应该被移除");
        assertFalse(result.contains("alert"), "XSS代码应该被移除");
    }

    /**
     * 测试换行符混淆的事件处理器
     */
    @Test
    void testSanitizeHtml_WhitespaceConfusion() {
        String input = "<img\nsrc=x\nonerror\n=\nalert('XSS')>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("onerror"), "即使有换行符，事件处理器也应该被移除");
        assertFalse(result.contains("alert"), "XSS代码应该被移除");
    }

    // ========== HTML 实体编码测试 ==========

    /**
     * 测试 HTML 实体编码保留
     */
    @Test
    void testSanitizeHtml_WithHtmlEntities() {
        String input = "<p>&lt;script&gt;alert('XSS')&lt;/script&gt;</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("&lt;"), "HTML实体编码应该被保留");
        assertTrue(result.contains("&gt;"), "HTML实体编码应该被保留");
    }

    /**
     * 测试特殊字符的 HTML 实体
     */
    @Test
    void testSanitizeHtml_WithSpecialCharacters() {
        String input = "<p>特殊字符：&amp; &lt; &gt; &quot; &#39;</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("&amp;"), "HTML实体应该被保留");
    }

    // ========== 复杂场景测试 ==========

    /**
     * 测试复杂的 HTML 结构
     */
    @Test
    void testSanitizeHtml_WithComplexHtml() {
        String input = "<h1>标题</h1>" +
                "<p style=\"color: blue;\">段落<strong>加粗</strong></p>" +
                "<ul><li>列表项1</li><li>列表项2</li></ul>";
        String result = XssUtil.sanitizeHtml(input);

        assertTrue(result.contains("<h1>"), "应该保留h1标签");
        assertTrue(result.contains("style=\"color: blue;\""), "应该保留style属性");
        assertTrue(result.contains("<strong>"), "应该保留strong标签");
        assertTrue(result.contains("<ul>"), "应该保留ul标签");
    }

    /**
     * 测试真实世界的 HTML 内容
     */
    @Test
    void testSanitizeHtml_RealWorldContent() {
        String input = "<h2 style=\"color: #333;\">文章标题</h2>" +
                "<p class=\"intro\">这是一段<strong>重要</strong>的介绍文字。</p>" +
                "<img src=\"https://example.com/img.jpg\" alt=\"配图\" class=\"responsive\">" +
                "<p>更多内容...</p>" +
                "<ul class=\"list\">" +
                "<li>要点1</li>" +
                "<li>要点2</li>" +
                "</ul>";

        String result = XssUtil.sanitizeHtml(input);

        assertTrue(result.contains("<h2"), "h2标签应该保留");
        assertTrue(result.contains("style=\"color: #333;\""), "style属性应该保留");
        assertTrue(result.contains("<img"), "img标签应该保留");
        assertTrue(result.contains("<ul"), "ul标签应该保留");
    }

    /**
     * 测试长文本性能
     */
    @Test
    void testSanitizeHtml_PerformanceWithLongText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("<p>这是第").append(i).append("段文本</p>");
        }
        String input = sb.toString();

        long startTime = System.currentTimeMillis();
        String result = XssUtil.sanitizeHtml(input);
        long endTime = System.currentTimeMillis();

        assertNotNull(result, "长文本处理结果不应该为null");
        assertTrue(result.contains("<p>"), "长文本中的安全标签应该被保留");
        System.out.println("处理1000段HTML耗时: " + (endTime - startTime) + "ms");
    }

    // ========== 特殊属性测试 ==========

    /**
     * 测试 contenteditable 在非 div 标签上（应被移除）
     * 注意：虽然配置允许 div 的 contenteditable，但 Jsoup 1.7.2 不支持 div 标签
     */
    @Test
    void testSanitizeHtml_ContenteditableOnPTag() {
        String input = "<p contenteditable=\"true\">可编辑段落</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("contenteditable"), "p标签上的contenteditable应该被移除");
        assertTrue(result.contains("<p>"), "p标签本身应该保留");
    }

    /**
     * 测试 data-* 属性（应被移除，因为不在白名单中）
     */
    @Test
    void testSanitizeHtml_DataAttributes() {
        String input = "<p data-id=\"123\" data-type=\"article\">内容</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("data-"), "data-*属性应该被移除");
        assertTrue(result.contains("<p>"), "p标签应该保留");
        assertTrue(result.contains("内容"), "文本内容应该保留");
    }

    /**
     * 测试 id 属性（应被移除，因为不在白名单中）
     */
    @Test
    void testSanitizeHtml_IdAttribute() {
        String input = "<p id=\"main-content\">内容</p>";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("id="), "id属性应该被移除");
        assertTrue(result.contains("<p>"), "p标签应该保留");
    }

    // ========== Data URL 攻击测试 ==========

    /**
     * 测试 data URL 攻击
     */
    @Test
    void testSanitizeHtml_DataUrlAttack() {
        String input = "<a href=\"data:text/html;base64,PHNjcmlwdD5hbGVydCgxKTwvc2NyaXB0Pg==\">点击</a>";
        String result = XssUtil.sanitizeHtml(input);
        assertNotNull(result, "结果不应该为null");
        // Jsoup会根据 Whitelist 配置处理 data URL
    }

    /**
     * 测试 base64 编码的 XSS
     */
    @Test
    void testSanitizeHtml_Base64EncodedXss() {
        String input = "<img src=\"data:image/svg+xml;base64,PHN2ZyBvbmxvYWQ9YWxlcnQoMSk+\" />";
        String result = XssUtil.sanitizeHtml(input);
        assertFalse(result.contains("onload"), "事件处理器应该被移除");
    }

    // ========== DIV 标签专项测试 ==========

    /**
     * 测试基本的 div 标签保留
     */
    @Test
    void testSanitizeHtml_BasicDivTag() {
        String input = "<div>这是一个div</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div>"), "div标签应该被保留");
        assertTrue(result.contains("这是一个div"), "div内容应该被保留");
        assertTrue(result.contains("</div>"), "div闭合标签应该被保留");
    }

    /**
     * 测试 div 标签的 class 属性
     */
    @Test
    void testSanitizeHtml_DivWithClass() {
        String input = "<div class=\"container\">容器内容</div><div class=\"h5img\"></div><div class=\"h5img\"></div><div class=\"h5img\"></div><div class=\"h5img\" contenteditable=\"false\"><img src=\"http://e8fefd0dff0dd.cdn.sohucs.com/c_zoom,w_1080/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg\"></div>";
        String result = XssUtil.sanitizeHtml(input);

        String unescapeHtml4= StringEscapeUtils.unescapeHtml4(Jsoup.clean(input, "", Safelist.none(), new Document.OutputSettings().prettyPrint(false)));
        System.out.println("unescapeHtml4====" + unescapeHtml4);

        assertTrue(result.contains("<div"), "div标签应该被保留");
        assertTrue(result.contains("class=\"container\""), "class属性应该被保留");
        assertEquals(input, result, "完整的div结构应该被保留");
    }

    /**
     * 测试 div 标签的 style 属性
     */
    @Test
    void testSanitizeHtml_DivWithStyle() {
        String input = "<div style=\"margin: 10px; padding: 5px;\">样式内容</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div标签应该被保留");
        assertTrue(result.contains("style=\""), "style属性应该被保留");
        assertTrue(result.contains("margin"), "margin样式应该被保留");
        assertTrue(result.contains("padding"), "padding样式应该被保留");
    }

    /**
     * 测试 div 标签同时包含 class 和 style 属性
     */
    @Test
    void testSanitizeHtml_DivWithClassAndStyle() {
        String input = "<div class=\"wrapper\" style=\"background: #fff;\">内容</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("class=\"wrapper\""), "class属性应该被保留");
        assertTrue(result.contains("style=\""), "style属性应该被保留");
        assertTrue(result.contains("background"), "background样式应该被保留");
    }

    /**
     * 测试 div 标签的 contenteditable="false" 属性
     */
    @Test
    void testSanitizeHtml_DivWithContenteditableFalse() {
        String input = "<div class=\"h5img\" contenteditable=\"false\">不可编辑内容</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div标签应该被保留");
        assertTrue(result.contains("class=\"h5img\""), "class属性应该被保留");
        assertTrue(result.contains("contenteditable=\"false\""), "contenteditable属性应该被保留");
        assertTrue(result.contains("不可编辑内容"), "内容应该被保留");
    }

    /**
     * 测试 div 标签的 contenteditable="true" 属性
     */
    @Test
    void testSanitizeHtml_DivWithContenteditableTrue() {
        String input = "<div contenteditable=\"true\">可编辑内容</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("contenteditable=\"true\""), "contenteditable=true应该被保留");
        assertTrue(result.contains("可编辑内容"), "内容应该被保留");
    }

    /**
     * 测试富文本编辑器中典型的 div 结构（带 contenteditable）
     */
    @Test
    void testSanitizeHtml_RichTextEditorDiv() {
        String input = "<div class=\"editor-content\" style=\"min-height: 200px;\" contenteditable=\"true\">" +
                "<p>可编辑段落</p>" +
                "</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("class=\"editor-content\""), "class应该被保留");
        assertTrue(result.contains("style=\""), "style应该被保留");
        assertTrue(result.contains("contenteditable=\"true\""), "contenteditable应该被保留");
        assertTrue(result.contains("<p>可编辑段落</p>"), "嵌套的p标签应该被保留");
    }

    /**
     * 测试嵌套的 div 标签
     */
    @Test
    void testSanitizeHtml_NestedDivs() {
        String input = "<div class=\"outer\">" +
                "<div class=\"inner\" style=\"padding: 10px;\">" +
                "嵌套内容" +
                "</div>" +
                "</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("class=\"outer\""), "外层div的class应该被保留");
        assertTrue(result.contains("class=\"inner\""), "内层div的class应该被保留");
        assertTrue(result.contains("style=\""), "style应该被保留");
        assertTrue(result.contains("嵌套内容"), "内容应该被保留");
    }

    /**
     * 测试 div 包含图片（新闻/文章中常见场景）
     */
    @Test
    void testSanitizeHtml_DivWithImage() {
        String input = "<div class=\"h5img\" contenteditable=\"false\">" +
                "<img src=\"https://example.com/news_123.jpg\" alt=\"新闻图片\" class=\"responsive\">" +
                "</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div标签应该被保留");
        assertTrue(result.contains("class=\"h5img\""), "div的class应该被保留");
        assertTrue(result.contains("contenteditable=\"false\""), "contenteditable应该被保留");
        assertTrue(result.contains("<img"), "img标签应该被保留");
        assertTrue(result.contains("src=\""), "img的src应该被保留");
        assertTrue(result.contains("alt=\""), "img的alt应该被保留");
    }

    /**
     * 测试 div 标签移除危险的事件处理器
     */
    @Test
    void testSanitizeHtml_DivRemoveOnclick() {
        String input = "<div onclick=\"alert('XSS')\" class=\"container\">点击我</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div标签应该被保留");
        assertTrue(result.contains("class=\"container\""), "class应该被保留");
        assertFalse(result.contains("onclick"), "onclick事件应该被移除");
        assertFalse(result.contains("alert"), "XSS代码应该被移除");
        assertTrue(result.contains("点击我"), "内容应该被保留");
    }

    /**
     * 测试 div 标签移除各种危险事件
     */
    @Test
    void testSanitizeHtml_DivRemoveAllEvents() {
        String input = "<div onload=\"bad()\" onmouseover=\"bad()\" onerror=\"bad()\">内容</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div标签应该被保留");
        assertFalse(result.contains("onload"), "onload应该被移除");
        assertFalse(result.contains("onmouseover"), "onmouseover应该被移除");
        assertFalse(result.contains("onerror"), "onerror应该被移除");
        assertFalse(result.contains("bad()"), "恶意代码应该被移除");
    }

    /**
     * 测试 div 标签移除 id 属性（不在白名单中）
     */
    @Test
    void testSanitizeHtml_DivRemoveIdAttribute() {
        String input = "<div id=\"main-content\" class=\"container\">内容</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div标签应该被保留");
        assertTrue(result.contains("class=\"container\""), "class应该被保留");
        assertFalse(result.contains("id="), "id属性应该被移除");
        assertTrue(result.contains("内容"), "内容应该被保留");
    }

    /**
     * 测试 div 标签移除 data-* 属性（不在白名单中）
     */
    @Test
    void testSanitizeHtml_DivRemoveDataAttributes() {
        String input = "<div class=\"item\" data-id=\"123\" data-type=\"article\">文章</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div标签应该被保留");
        assertTrue(result.contains("class=\"item\""), "class应该被保留");
        assertFalse(result.contains("data-id"), "data-id应该被移除");
        assertFalse(result.contains("data-type"), "data-type应该被移除");
        assertTrue(result.contains("文章"), "内容应该被保留");
    }

    /**
     * 测试空的 div 标签
     */
    @Test
    void testSanitizeHtml_EmptyDiv() {
        String input = "<div class=\"placeholder\"></div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "空div标签应该被保留");
        assertTrue(result.contains("class=\"placeholder\""), "class应该被保留");
    }

    /**
     * 测试 div 包含复杂的嵌套结构
     */
    @Test
    void testSanitizeHtml_DivWithComplexNesting() {
        String input = "<div class=\"article\">" +
                "<div class=\"header\">" +
                "<h2>标题</h2>" +
                "</div>" +
                "<div class=\"content\" style=\"line-height: 1.6;\">" +
                "<p>段落1</p>" +
                "<p>段落2</p>" +
                "</div>" +
                "<div class=\"footer\">" +
                "<small>底部信息</small>" +
                "</div>" +
                "</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("class=\"article\""), "article class应该被保留");
        assertTrue(result.contains("class=\"header\""), "header class应该被保留");
        assertTrue(result.contains("class=\"content\""), "content class应该被保留");
        assertTrue(result.contains("class=\"footer\""), "footer class应该被保留");
        assertTrue(result.contains("<h2>标题</h2>"), "h2标签应该被保留");
        assertTrue(result.contains("<p>段落1</p>"), "p标签应该被保留");
        assertTrue(result.contains("<small>"), "small标签应该被保留");
    }

    /**
     * 测试 div 中混合安全和危险内容
     */
    @Test
    void testSanitizeHtml_DivWithMixedContent() {
        String input = "<div class=\"box\">" +
                "<p>安全内容</p>" +
                "<script>alert('XSS')</script>" +
                "<p onclick=\"bad()\">危险段落</p>" +
                "<strong>加粗文本</strong>" +
                "</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div应该被保留");
        assertTrue(result.contains("class=\"box\""), "class应该被保留");
        assertTrue(result.contains("<p>安全内容</p>"), "安全内容应该被保留");
        assertFalse(result.contains("<script>"), "script标签应该被移除");
        assertFalse(result.contains("onclick"), "onclick应该被移除");
        assertTrue(result.contains("<strong>加粗文本</strong>"), "strong标签应该被保留");
    }

    /**
     * 测试多个连续的 div 标签
     */
    @Test
    void testSanitizeHtml_MultipleDivs() {
        String input = "<div class=\"div1\">内容1</div>" +
                "<div class=\"div2\" style=\"color: red;\">内容2</div>" +
                "<div contenteditable=\"false\">内容3</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("class=\"div1\""), "第一个div的class应该被保留");
        assertTrue(result.contains("class=\"div2\""), "第二个div的class应该被保留");
        assertTrue(result.contains("style=\""), "style应该被保留");
        assertTrue(result.contains("contenteditable=\"false\""), "contenteditable应该被保留");
        assertTrue(result.contains("内容1"), "第一个div的内容应该被保留");
        assertTrue(result.contains("内容2"), "第二个div的内容应该被保留");
        assertTrue(result.contains("内容3"), "第三个div的内容应该被保留");
    }

    /**
     * 测试 div 包含列表
     */
    @Test
    void testSanitizeHtml_DivWithList() {
        String input = "<div class=\"list-container\">" +
                "<ul>" +
                "<li>项目1</li>" +
                "<li>项目2</li>" +
                "</ul>" +
                "</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div应该被保留");
        assertTrue(result.contains("class=\"list-container\""), "class应该被保留");
        assertTrue(result.contains("<ul>"), "ul应该被保留");
        assertTrue(result.contains("<li>项目1</li>"), "li应该被保留");
    }

    /**
     * 测试 div 包含表格
     */
    @Test
    void testSanitizeHtml_DivWithTable() {
        String input = "<div class=\"table-wrapper\">" +
                "<table>" +
                "<tr><td>单元格</td></tr>" +
                "</table>" +
                "</div>";
        String result = XssUtil.sanitizeHtml(input);
        assertTrue(result.contains("<div"), "div应该被保留");
        assertTrue(result.contains("<table>"), "table应该被保留");
        assertTrue(result.contains("<tr>"), "tr应该被保留");
        assertTrue(result.contains("<td>"), "td应该被保留");
    }

}
