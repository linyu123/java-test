package com.example.usermanagement.util.sanitizer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.owasp.validator.html.AntiSamy;
import org.owasp.validator.html.CleanResults;
import org.owasp.validator.html.Policy;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.*;

/**
 * 对比测试：antisamy.xml vs antisamy-custom.xml
 * 验证两个配置文件对空标签的处理行为差异
 */
@DisplayName("AntiSamy 配置文件对比测试")
class AntiSamyCompareTest {

    @Test
    @DisplayName("对比两个配置文件对空标签的处理")
    void compareEmptyTagBehavior() throws Exception {
        // given - 完全为空的标签
        String input = "<div class=\"h5img\"></div>";

        // when - 使用 antisamy.xml 处理
        String result1 = cleanWithPolicy(input, "antisamy.xml");
        
        // when - 使用 antisamy-custom.xml 处理
        String result2 = cleanWithPolicy(input, "antisamy-custom.xml");

        // then - 输出对比结果
        System.out.println("========================================");
        System.out.println("输入: " + input);
        System.out.println("----------------------------------------");
        System.out.println("antisamy.xml 输出: '" + result1 + "'");
        System.out.println("antisamy.xml 是否保留: " + !result1.isEmpty());
        System.out.println("----------------------------------------");
        System.out.println("antisamy-custom.xml 输出: '" + result2 + "'");
        System.out.println("antisamy-custom.xml 是否保留: " + !result2.isEmpty());
        System.out.println("========================================");
        
        // 验证行为
        assertThat(result1)
                .as("antisamy.xml 应该保留空标签")
                .isNotEmpty()
                .contains("<div");
        
        assertThat(result2)
                .as("antisamy-custom.xml 应该保留空标签")
                .isNotEmpty()
                .contains("<div");
    }

    @Test
    @DisplayName("对比两个配置文件对带内容标签的处理")
    void compareTagWithContent() throws Exception {
        // given - 包含内容的标签
        String input = "<div class=\"h5img\">内容</div>";

        // when
        String result1 = cleanWithPolicy(input, "antisamy.xml");
        String result2 = cleanWithPolicy(input, "antisamy-custom.xml");

        // then
        System.out.println("========================================");
        System.out.println("输入: " + input);
        System.out.println("----------------------------------------");
        System.out.println("antisamy.xml 输出: " + result1);
        System.out.println("antisamy-custom.xml 输出: " + result2);
        System.out.println("========================================");
        
        assertThat(result1).contains("<div class=\"h5img\">内容</div>");
        assertThat(result2).contains("<div class=\"h5img\">内容</div>");
    }

    @Test
    @DisplayName("对比两个配置文件对包含占位符空标签的处理")
    void compareEmptyTagWithPlaceholder() throws Exception {
        // given - 包含零宽空格的标签
        String input = "<div class=\"h5img\">\u200B</div>";

        // when
        String result1 = cleanWithPolicy(input, "antisamy.xml");
        String result2 = cleanWithPolicy(input, "antisamy-custom.xml");

        // then
        System.out.println("========================================");
        System.out.println("输入: <div class=\"h5img\">\\u200B</div>");
        System.out.println("----------------------------------------");
        System.out.println("antisamy.xml 输出: " + result1);
        System.out.println("antisamy-custom.xml 输出: " + result2);
        System.out.println("========================================");
        
        assertThat(result1).contains("<div");
        assertThat(result2).contains("<div");
    }

    @Test
    @DisplayName("对比配置指令")
    void compareDirectives() throws Exception {
        // when
        Policy policy1 = loadPolicy("antisamy.xml");
        Policy policy2 = loadPolicy("antisamy-custom.xml");

        // then
        System.out.println("========================================");
        System.out.println("配置指令对比:");
        System.out.println("----------------------------------------");
        
        String[] directives = {"useXHTML", "formatOutput", "preserveSpace", "preserveComments"};
        
        for (String directive : directives) {
            String value1 = policy1.getDirective(directive);
            String value2 = policy2.getDirective(directive);
            
            // 处理 null 值
            if (value1 == null) value1 = "null";
            if (value2 == null) value2 = "null";
            
            System.out.printf("%-20s | antisamy.xml: %-8s | antisamy-custom.xml: %-8s | 是否相同: %s%n",
                    directive, value1, value2, value1.equals(value2) ? "✅" : "❌");
        }
        System.out.println("========================================");
    }

    /**
     * 使用指定策略文件清理 HTML
     */
    private String cleanWithPolicy(String html, String policyFile) throws Exception {
        Policy policy = loadPolicy(policyFile);
        AntiSamy antiSamy = new AntiSamy();
        CleanResults results = antiSamy.scan(html, policy);
        return results.getCleanHTML();
    }

    /**
     * 加载策略文件
     */
    private Policy loadPolicy(String policyFile) throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(policyFile)) {
            if (is == null) {
                throw new RuntimeException(policyFile + " not found in classpath");
            }
            return Policy.getInstance(is);
        }
    }
}
