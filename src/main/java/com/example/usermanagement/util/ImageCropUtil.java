package com.example.usermanagement.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 图片裁剪参数处理工具类
 * 用于判断和移除图片URL中的裁剪参数
 * 
 * @author xinfazhang
 * @since 2026-01-11
 */
public class ImageCropUtil {

    /**
     * 匹配常见的图片裁剪参数模式
     * 支持的格式：
     * - c_zoom,w_1080       (以c_开头的裁剪参数)
     * - c_fill,w_800,h_600  (以c_开头的裁剪参数)
     * - w_1920,h_1080       (以w_开头的宽高参数)
     * - h_600,w_800         (以h_开头的高度参数)
     * - resize_w_500       (以resize_开头的裁剪参数)
     * 等等
     * 
     * 正则说明：
     * 第1组: https?://[^/]+ - 协议+域名(包括端口)
     * 第2组: 裁剪参数，必须满足以下任一条件：
     *        - 包含逗号 (,)
     *        - 以 c_, w_, h_, resize_ 开头
     * 第3组: .+ - 实际图片路径
     * 
     * 注意：test_200232, user_123 等普通路径不会被识别为裁剪参数
     */
    private static final Pattern CROP_PARAM_PATTERN = Pattern.compile(
        "^(https?://[^/]+)/((?:[a-z0-9,_]*,)|(?:(?:c|w|h|resize)_[a-z0-9,_]*))/(.+)$",
        Pattern.CASE_INSENSITIVE
    );

    /**
     * 判断图片URL是否包含裁剪参数
     * 
     * @param imageUrl 图片URL
     * @return 如果包含裁剪参数返回true，否则返回false
     */
    public static boolean hasCropParams(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return false;
        }
        
        Matcher matcher = CROP_PARAM_PATTERN.matcher(imageUrl);
        return matcher.matches();
    }

    /**
     * 移除图片URL中的裁剪参数，只保留原图地址
     * 
     * @param imageUrl 包含裁剪参数的图片URL
     * @return 移除裁剪参数后的原图URL，如果不包含裁剪参数则返回原URL
     * 
     * @example
     * 输入: http://e8fefd0dff0dd.cdn.sohucs.com/c_zoom,w_1080/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg
     * 输出: http://e8fefd0dff0dd.cdn.sohucs.com/news_91bbae21d0ca4cf0b2fb709cf2ea831c.jpg
     */
    public static String removeCropParams(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return imageUrl;
        }
        
        Matcher matcher = CROP_PARAM_PATTERN.matcher(imageUrl);
        if (matcher.matches()) {
            // 第1组：协议+域名
            // 第2组：裁剪参数（需要移除）
            // 第3组：实际图片路径
            String protocol = matcher.group(1);
            String imagePath = matcher.group(3);
            return protocol + "/" + imagePath;
        }
        
        return imageUrl;
    }

    /**
     * 批量移除图片URL数组中的裁剪参数
     * 
     * @param imageUrls 图片URL数组
     * @return 移除裁剪参数后的图片URL数组
     */
    public static String[] removeCropParams(String[] imageUrls) {
        if (imageUrls == null || imageUrls.length == 0) {
            return imageUrls;
        }
        
        String[] result = new String[imageUrls.length];
        for (int i = 0; i < imageUrls.length; i++) {
            result[i] = removeCropParams(imageUrls[i]);
        }
        return result;
    }

    /**
     * 获取图片URL中的裁剪参数部分
     * 
     * @param imageUrl 图片URL
     * @return 裁剪参数字符串，如果不存在则返回null
     */
    public static String getCropParams(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return null;
        }
        
        Matcher matcher = CROP_PARAM_PATTERN.matcher(imageUrl);
        if (matcher.matches()) {
            return matcher.group(2);
        }
        
        return null;
    }
}
