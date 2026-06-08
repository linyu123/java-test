package com.example.usermanagement.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @ClassName ImageUrlUtil
 * @Description todo
 * @Author xinfazhang
 * @Date 2026/1/10 20:10
 * @Version 1.0
 */
public class ImageUrlUtil {


    public boolean isNormalizedNewsUrl(String url) {
        Pattern pattern = Pattern.compile("^(https?://[^/]+)/news_.+(.*)(\\.\\w+)$$");
        Matcher matcher = pattern.matcher(url);
        return matcher.matches();
    }

    public boolean isNormalizedNDFSUrl(String url) {
        Pattern pattern = Pattern.compile("^(https?://[^/]+)/300176.+(.*)(\\.\\w+)$$");
        Matcher matcher = pattern.matcher(url);
        return matcher.matches();
    }


}
