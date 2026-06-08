package com.example.usermanagement.util;


import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

/**
 * @ClassName XssUtil
 * @Description todo
 * @Author xinfazhang
 * @Date 2026/1/10 13:48
 * @Version 1.0
 */

public class XssUtil {


    private static final Safelist SAFELIST = Safelist.relaxed();

    static {
        // 可根据业务需要额外放开或收紧属性，这里示例保留常见的 class 和 style
        SAFELIST.addAttributes(":all", "class", "style");
        // 允许 div 标签保留 contenteditable 属性（例如 <div class="h5img" contenteditable="false">）
        SAFELIST.addAttributes("div", "contenteditable");
    }


    public static String sanitizeHtml(String html) {
        if (html == null || html.isEmpty()) {
            return html;
        }
        // 禁用格式化输出，保持原始HTML格式（不添加换行符和缩进）
        Document.OutputSettings outputSettings = new Document.OutputSettings();
        outputSettings.prettyPrint(false);
        return Jsoup.clean(html, "", SAFELIST, outputSettings);
    }

    public static String sanitize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        // 禁用格式化输出，保持原始HTML格式（不添加换行符和缩进）
        Document.OutputSettings outputSettings = new Document.OutputSettings();
        outputSettings.prettyPrint(false);
        return Jsoup.clean(input, "", SAFELIST, outputSettings);
    }





}
