package com.example.usermanagement.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Base62Util 使用示例
 * 
 * @author System
 * @since 1.0.0
 */
//@Component  // 取消注释以运行示例
public class Base62UtilExample implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Base62Util 使用示例 ===");
        
        // 1. 字符串编码解码示例
        System.out.println("\n1. 字符串编码解码:");
        String originalText = "Hello World 你好世界!";
        String encodedText = Base62Util.encode(originalText);
        String decodedText = Base62Util.decode(encodedText);
        
        System.out.println("原始文本: " + originalText);
        System.out.println("编码结果: " + encodedText);
        System.out.println("解码结果: " + decodedText);
        System.out.println("编码解码是否一致: " + originalText.equals(decodedText));
        
        // 2. 数字编码解码示例
        System.out.println("\n2. 数字编码解码:");
        long[] testNumbers = {0, 1, -1, 123456789L, -987654321L, Long.MAX_VALUE, Long.MIN_VALUE};
        
        for (long number : testNumbers) {
            String encodedNumber = Base62Util.encodeNumber(number);
            long decodedNumber = Base62Util.decodeNumber(encodedNumber);
            
            System.out.printf("原始数字: %d, 编码: %s, 解码: %d, 一致: %b%n", 
                            number, encodedNumber, decodedNumber, number == decodedNumber);
        }
        
        // 3. 随机Base62字符串生成示例
        System.out.println("\n3. 随机Base62字符串生成:");
        for (int length = 5; length <= 20; length += 5) {
            String randomString = Base62Util.generateRandomBase62(length);
            System.out.println("长度 " + length + ": " + randomString);
        }
        
        // 4. Base62格式验证示例
        System.out.println("\n4. Base62格式验证:");
        String[] testStrings = {
            "abc123XYZ",     // 有效
            "Hello123",      // 有效
            "-123",          // 有效（负数）
            "test@string",   // 无效（包含@）
            "hello world",   // 无效（包含空格）
            "",              // 无效（空字符串）
            "ValidBase62"    // 有效
        };
        
        for (String testString : testStrings) {
            boolean isValid = Base62Util.isValidBase62(testString);
            System.out.printf("'%s' 是否为有效Base62: %b%n", testString, isValid);
        }
        
        // 5. 实际应用场景示例
        System.out.println("\n5. 实际应用场景:");
        
        // 场景1: 生成短URL ID
        System.out.println("短URL ID生成:");
        long urlId = 123456789L;
        String shortId = Base62Util.encodeNumber(urlId);
        System.out.println("URL ID: " + urlId + " -> 短ID: " + shortId);
        
        // 场景2: 用户会话令牌
        System.out.println("会话令牌生成:");
        String sessionToken = Base62Util.generateRandomBase62(32);
        System.out.println("会话令牌: " + sessionToken);
        
        // 场景3: 数据压缩传输
        System.out.println("数据编码传输:");
        String jsonData = "{\"userId\":12345,\"userName\":\"张三\",\"email\":\"zhangsan@example.com\"}";
        String encodedData = Base62Util.encode(jsonData);
        String decodedData = Base62Util.decode(encodedData);
        
        System.out.println("原始JSON: " + jsonData);
        System.out.println("编码长度: " + encodedData.length() + " (原长度: " + jsonData.length() + ")");
        System.out.println("解码恢复: " + decodedData);
        System.out.println("数据完整性: " + jsonData.equals(decodedData));
        
        System.out.println("\n=== 示例结束 ===");
    }
}