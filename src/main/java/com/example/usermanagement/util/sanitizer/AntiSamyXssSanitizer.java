package com.example.usermanagement.util.sanitizer;

import com.example.usermanagement.config.XssProperties;
import org.owasp.validator.html.AntiSamy;
import org.owasp.validator.html.CleanResults;
import org.owasp.validator.html.Policy;
import org.owasp.validator.html.PolicyException;
import org.owasp.validator.html.ScanException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;

/**
 * 基于 AntiSamy 的 XSS 清理器实现
 */
@Component("antisamySanitizer")
public class AntiSamyXssSanitizer implements XssSanitizer {

    private static final Logger logger = LoggerFactory.getLogger(AntiSamyXssSanitizer.class);

    @Autowired
    private XssProperties xssProperties;

    @Autowired
    private ResourceLoader resourceLoader;

    private Policy policy;

    @PostConstruct
    public void init() {
        try {
            String policyPath = xssProperties.getAntisamy().getPolicy();
            Resource resource = resourceLoader.getResource(policyPath);
            
            if (!resource.exists()) {
                logger.warn("AntiSamy policy file not found: {}, using default ebay policy", policyPath);
                // 如果自定义策略文件不存在，使用 AntiSamy 内置的 ebay 策略
                try (InputStream is = getClass().getClassLoader().getResourceAsStream("antisamy-ebay.xml")) {
                    if (is != null) {
                        policy = Policy.getInstance(is);
                    } else {
                        throw new RuntimeException("Default AntiSamy policy (antisamy-ebay.xml) not found");
                    }
                }
            } else {
                try (InputStream is = resource.getInputStream()) {
                    policy = Policy.getInstance(is);
                }
            }
            
            logger.info("AntiSamy XSS Sanitizer initialized successfully");
        } catch (PolicyException | IOException e) {
            logger.error("Failed to initialize AntiSamy policy", e);
            throw new RuntimeException("Failed to initialize AntiSamy policy", e);
        }
    }

    @Override
    public String sanitize(String html) {
        if (html == null || html.isEmpty()) {
            return html;
        }

        try {
            AntiSamy antiSamy = new AntiSamy();
            CleanResults results = antiSamy.scan(html, policy);
            
            // 可选：记录清理的错误信息用于审计
            if (results.getNumberOfErrors() > 0) {
                logger.debug("AntiSamy cleaned HTML with {} errors", results.getNumberOfErrors());
            }
            
            return results.getCleanHTML();
        } catch (ScanException | PolicyException e) {
            logger.error("Failed to sanitize HTML with AntiSamy: input={}, error={}", html, e.getMessage(), e);
            // 出错时返回空字符串，避免潜在的 XSS 风险
            return "";
        }
    }

    @Override
    public String getName() {
        return "AntiSamy";
    }
}
