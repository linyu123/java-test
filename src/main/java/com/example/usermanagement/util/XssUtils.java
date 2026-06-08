package com.example.usermanagement.util;

import com.example.usermanagement.config.XssProperties;
import com.example.usermanagement.util.sanitizer.XssSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * XSS 工具类，用于对富文本 HTML 内容进行清理，防止 XSS 攻击。
 * 支持 Jsoup 和 AntiSamy 两种实现，通过配置文件切换。
 */
@Component
public class XssUtils {

    private static XssSanitizer sanitizer;

    @Autowired
    private XssProperties xssProperties;

    @Autowired
    private ApplicationContext applicationContext;

    @PostConstruct
    public void init() {
        String sanitizerType = xssProperties.getSanitizer();
        String beanName = sanitizerType + "Sanitizer";
        
        try {
            sanitizer = applicationContext.getBean(beanName, XssSanitizer.class);
            System.out.println("XSS Sanitizer initialized: " + sanitizer.getName());
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize XSS sanitizer: " + beanName, e);
        }
    }

    /**
     * 清理富文本 HTML 内容，移除潜在的 XSS 攻击代码。
     *
     * @param html 原始 HTML 字符串
     * @return 清理后的安全 HTML 字符串
     */
    public static String sanitizeHtml(String html) {
        if (sanitizer == null) {
            throw new IllegalStateException("XSS Sanitizer not initialized");
        }
        return sanitizer.sanitize(html);
    }

    /**
     * 对普通字符串进行简单的 XSS 处理（如果业务中某些字段允许部分 HTML，则仍可复用此方法）。
     *
     * @param value 原始字符串
     * @return 处理后的字符串
     */
    public static String sanitize(String value) {
        return sanitizeHtml(value);
    }

    /**
     * 获取当前使用的清理器名称
     *
     * @return 清理器名称
     */
    public static String getCurrentSanitizerName() {
        return sanitizer != null ? sanitizer.getName() : "Not Initialized";
    }
}
