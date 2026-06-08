package com.example.usermanagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * XSS 防护配置属性
 */
@Component
@ConfigurationProperties(prefix = "xss")
public class XssProperties {

    /**
     * XSS 清理器类型: jsoup 或 antisamy
     */
    private String sanitizer = "jsoup";

    /**
     * AntiSamy 配置
     */
    private AntiSamy antisamy = new AntiSamy();

    public String getSanitizer() {
        return sanitizer;
    }

    public void setSanitizer(String sanitizer) {
        this.sanitizer = sanitizer;
    }

    public AntiSamy getAntisamy() {
        return antisamy;
    }

    public void setAntisamy(AntiSamy antisamy) {
        this.antisamy = antisamy;
    }

    public static class AntiSamy {
        /**
         * AntiSamy 策略文件路径
         */
        private String policy = "classpath:antisamy-custom.xml";

        public String getPolicy() {
            return policy;
        }

        public void setPolicy(String policy) {
            this.policy = policy;
        }
    }
}
