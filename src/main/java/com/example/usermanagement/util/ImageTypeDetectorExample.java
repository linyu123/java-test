package com.example.usermanagement.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * ImageTypeDetector使用示例
 */
public class ImageTypeDetectorExample {
    
    public static void main(String[] args) {
        System.out.println("=== ImageTypeDetector 使用示例 ===\n");
        
        // 示例1：检测字节数组
        demonstrateByteArrayDetection();
        
        // 示例2：检测文件
        demonstrateFileDetection();
        
        // 示例3：检测各种图片类型
        demonstrateVariousImageTypes();
        
        // 示例4：错误处理示例
        demonstrateErrorHandling();
        
        // 示例5：工具方法使用
        demonstrateUtilityMethods();
    }
    
    private static void demonstrateByteArrayDetection() {
        System.out.println("1. 字节数组检测示例:");
        
        // JPEG图片头
        byte[] jpegHeader = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};
        ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(jpegHeader);
        System.out.println("JPEG字节数组: " + result);
        
        // PNG图片头
        byte[] pngHeader = {(byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A};
        result = ImageTypeDetector.detectImageType(pngHeader);
        System.out.println("PNG字节数组: " + result);
        
        // 非图片文件（PDF头）
        byte[] pdfHeader = {(byte) 0x25, (byte) 0x50, (byte) 0x44, (byte) 0x46};
        result = ImageTypeDetector.detectImageType(pdfHeader);
        System.out.println("PDF字节数组: " + result);
        
        System.out.println();
    }
    
    private static void demonstrateFileDetection() {
        System.out.println("2. 文件检测示例:");
        
        try {
            // 创建测试文件
            Path tempDir = Files.createTempDirectory("image_test");
            
            // 创建JPEG测试文件
            Path jpegFile = tempDir.resolve("test.jpg");
            byte[] jpegContent = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10};
            Files.write(jpegFile, jpegContent);
            
            // 检测文件
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(jpegFile.toString());
            System.out.println("JPEG文件 (" + jpegFile + "): " + result);
            
            // 清理临时文件
            Files.deleteIfExists(jpegFile);
            Files.deleteIfExists(tempDir);
            
        } catch (IOException e) {
            System.out.println("文件操作失败: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    private static void demonstrateVariousImageTypes() {
        System.out.println("3. 各种图片类型检测:");
        
        // 定义各种图片格式的文件头
        Object[][] imageHeaders = {
            {"JPEG", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0}},
            {"PNG", new byte[]{(byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A}},
            {"GIF87a", new byte[]{(byte) 0x47, (byte) 0x49, (byte) 0x46, (byte) 0x38, (byte) 0x37, (byte) 0x61}},
            {"GIF89a", new byte[]{(byte) 0x47, (byte) 0x49, (byte) 0x46, (byte) 0x38, (byte) 0x39, (byte) 0x61}},
            {"BMP", new byte[]{(byte) 0x42, (byte) 0x4D}},
            {"WEBP", new byte[]{(byte) 0x52, (byte) 0x49, (byte) 0x46, (byte) 0x46, 0x00, 0x00, 0x00, 0x00, (byte) 0x57, (byte) 0x45, (byte) 0x42, (byte) 0x50}},
            {"ICO", new byte[]{(byte) 0x00, (byte) 0x00, (byte) 0x01, (byte) 0x00}},
            {"TIFF (Intel)", new byte[]{(byte) 0x49, (byte) 0x49, (byte) 0x2A, (byte) 0x00}},
            {"TIFF (Motorola)", new byte[]{(byte) 0x4D, (byte) 0x4D, (byte) 0x00, (byte) 0x2A}},
            {"HEIC", new byte[]{(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, (byte) 0x68, (byte) 0x65, (byte) 0x69, (byte) 0x63}},
            {"HEIF", new byte[]{(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, (byte) 0x6D, (byte) 0x69, (byte) 0x66, (byte) 0x31}},
            {"AVIF", new byte[]{(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, (byte) 0x61, (byte) 0x76, (byte) 0x69, (byte) 0x66}}
        };
        
        for (Object[] imageHeader : imageHeaders) {
            String format = (String) imageHeader[0];
            byte[] header = (byte[]) imageHeader[1];
            ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(header);
            System.out.printf("%-15s: %s%n", format, result);
        }
        
        System.out.println();
    }
    
    private static void demonstrateErrorHandling() {
        System.out.println("4. 错误处理示例:");
        
        // null输入
        ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType((byte[]) null);
        System.out.println("null字节数组: " + result);
        
        // 空字节数组
        result = ImageTypeDetector.detectImageType(new byte[0]);
        System.out.println("空字节数组: " + result);
        
        // 不存在的文件
        result = ImageTypeDetector.detectImageType("/non/existent/file.jpg");
        System.out.println("不存在的文件: " + result);
        
        // null文件路径
        result = ImageTypeDetector.detectImageType((String) null);
        System.out.println("null文件路径: " + result);
        
        System.out.println();
    }
    
    private static void demonstrateUtilityMethods() {
        System.out.println("5. 工具方法使用:");
        
        // 获取支持的图片类型
        ImageTypeDetector.ImageType[] supportedTypes = ImageTypeDetector.getSupportedImageTypes();
        System.out.println("支持的图片类型数量: " + supportedTypes.length);
        System.out.print("支持的类型: ");
        for (int i = 0; i < supportedTypes.length; i++) {
            System.out.print(supportedTypes[i].getName());
            if (i < supportedTypes.length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println();
        
        // 检查图片类型支持
        String[] testTypes = {"JPEG", "jpeg", "PNG", "GIF", "HEIF", "heic", "PDF", "TXT", null, ""};
        System.out.println("\\n图片类型支持检查:");
        for (String type : testTypes) {
            boolean supported = ImageTypeDetector.isSupportedImageType(type);
            System.out.printf("%-6s: %s%n", 
                type == null ? "null" : (type.isEmpty() ? "empty" : type), 
                supported ? "支持" : "不支持");
        }
        
        System.out.println();
    }
}