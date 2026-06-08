package com.example.usermanagement.util.sanitizer;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

/**
 * 基于 Jsoup 的 XSS 清理器实现
 */
@Component("jsoupSanitizer")
public class JsoupXssSanitizer implements XssSanitizer {

    private static final Safelist SAFELIST = Safelist.relaxed();

    static {
        // 可根据业务需要额外放开或收紧属性，这里示例保留常见的 class 和 style
        SAFELIST.addAttributes(":all", "class", "style");
        // 允许 div 标签保留 contenteditable 属性（例如 <div class="h5img" contenteditable="false">）
        SAFELIST.addAttributes("div", "contenteditable");
    }

    @Override
    public String sanitize(String html) {
        if (html == null || html.isEmpty()) {
            return html;
        }
        return Jsoup.clean(html, SAFELIST);
    }

    @Override
    public String getName() {
        return "Jsoup";
    }
}
