package com.example.usermanagement.util.sanitizer;

/**
 * XSS 清理器接口，定义 HTML 清理的统一方法
 */
public interface XssSanitizer {

    /**
     * 清理 HTML 内容，移除潜在的 XSS 攻击代码
     *
     * @param html 原始 HTML 字符串
     * @return 清理后的安全 HTML 字符串
     */
    String sanitize(String html);

    /**
     * 获取清理器名称
     *
     * @return 清理器名称
     */
    String getName();
}
