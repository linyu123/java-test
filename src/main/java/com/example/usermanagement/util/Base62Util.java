package com.example.usermanagement.util;

import io.seruco.encoding.base62.Base62;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Base62 编码解码工具类
 * 使用 Base62 算法对字符串和数字进行编码解码
 * 
 * @author System
 * @since 1.0.0
 */
@Component
public class Base62Util {
    
    private static final Base62 BASE62_INSTANCE = Base62.createInstance();
    
    /**
     * 将字符串编码为 Base62 格式
     * 
     * @param input 要编码的字符串
     * @return Base62 编码后的字符串
     * @throws IllegalArgumentException 如果输入为 null
     */
    public static String encode(String input) {
        if (input == null) {
            throw new IllegalArgumentException("输入字符串不能为 null");
        }
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        return new String(BASE62_INSTANCE.encode(bytes), StandardCharsets.UTF_8);
    }
    
    /**
     * 将 Base62 编码的字符串解码为原始字符串
     * 
     * @param encodedInput Base62 编码的字符串
     * @return 解码后的原始字符串
     * @throws IllegalArgumentException 如果输入为 null 或格式无效
     */
    public static String decode(String encodedInput) {
        if (encodedInput == null) {
            throw new IllegalArgumentException("编码字符串不能为 null");
        }
        try {
            byte[] decodedBytes = BASE62_INSTANCE.decode(encodedInput.getBytes(StandardCharsets.UTF_8));
            return new String(decodedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalArgumentException("无效的 Base62 编码格式: " + encodedInput, e);
        }
    }
    
    /**
     * 将长整型数字编码为 Base62 格式
     * 
     * @param number 要编码的数字
     * @return Base62 编码后的字符串
     */
    public static String encodeNumber(long number) {
        if (number == 0) {
            return "0";
        }
        
        // 使用 BigInteger 来处理 Long.MIN_VALUE
        BigInteger bigInteger = BigInteger.valueOf(number);
        boolean isNegative = bigInteger.compareTo(BigInteger.ZERO) < 0;
        if (isNegative) {
            bigInteger = bigInteger.negate();
        }
        
        StringBuilder result = new StringBuilder();
        String base62Chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        BigInteger base = BigInteger.valueOf(62);
        
        while (bigInteger.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] divideAndRemainder = bigInteger.divideAndRemainder(base);
            result.append(base62Chars.charAt(divideAndRemainder[1].intValue()));
            bigInteger = divideAndRemainder[0];
        }
        
        if (isNegative) {
            result.append('-');
        }
        
        return result.reverse().toString();
    }
    
    /**
     * 将 Base62 编码的字符串解码为长整型数字
     * 
     * @param encodedNumber Base62 编码的数字字符串
     * @return 解码后的数字
     * @throws IllegalArgumentException 如果输入为 null 或格式无效
     */
    public static long decodeNumber(String encodedNumber) {
        if (encodedNumber == null) {
            throw new IllegalArgumentException("编码数字字符串不能为 null");
        }
        
        if (encodedNumber.isEmpty()) {
            throw new IllegalArgumentException("编码数字字符串不能为空");
        }
        
        String base62Chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        boolean isNegative = encodedNumber.startsWith("-");
        String numberStr = isNegative ? encodedNumber.substring(1) : encodedNumber;
        
        BigInteger result = BigInteger.ZERO;
        BigInteger base = BigInteger.valueOf(62);
        
        for (char c : numberStr.toCharArray()) {
            int index = base62Chars.indexOf(c);
            if (index == -1) {
                throw new IllegalArgumentException("无效的 Base62 字符: " + c);
            }
            result = result.multiply(base).add(BigInteger.valueOf(index));
        }
        
        if (isNegative) {
            result = result.negate();
        }
        
        // 检查是否超出 long 范围
        if (result.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || 
            result.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
            throw new IllegalArgumentException("解码结果超出 long 类型范围: " + result);
        }
        
        return result.longValue();
    }
    
    /**
     * 生成指定长度的随机 Base62 字符串
     * 
     * @param length 生成字符串的长度
     * @return 随机的 Base62 字符串
     * @throws IllegalArgumentException 如果长度小于等于 0
     */
    public static String generateRandomBase62(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("长度必须大于 0");
        }
        
        String base62Chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            int randomIndex = (int) (Math.random() * 62);
            result.append(base62Chars.charAt(randomIndex));
        }
        
        return result.toString();
    }
    
    /**
     * 检查字符串是否为有效的 Base62 格式
     * 
     * @param input 要检查的字符串
     * @return 如果是有效的 Base62 格式返回 true，否则返回 false
     */
    public static boolean isValidBase62(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        
        String base62Chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        
        // 处理负数情况
        String checkStr = input.startsWith("-") ? input.substring(1) : input;
        
        for (char c : checkStr.toCharArray()) {
            if (base62Chars.indexOf(c) == -1) {
                return false;
            }
        }
        
        return true;
    }
}