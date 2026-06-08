package com.example.usermanagement.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * ImageTypeDetector 图片尺寸检测功能使用示例
 * 
 * @author System
 * @since 1.0.0
 */
//@Component  // 取消注释以运行示例
public class ImageDimensionsExample implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== ImageTypeDetector 图片尺寸检测功能示例 ===\n");
        
        // 1. 基本尺寸检测
        System.out.println("1. 基本图片尺寸检测:");
        demonstrateBasicDimensionDetection();
        
        // 2. 不同格式的尺寸检测
        System.out.println("\n2. 不同格式的尺寸检测:");
        demonstrateVariousFormatDimensions();
        
        // 3. 实际应用场景
        System.out.println("\n3. 实际应用场景:");
        demonstrateRealWorldUsage();
        
        System.out.println("\n=== 示例结束 ===\n");
    }
    
    private void demonstrateBasicDimensionDetection() {
        // 模拟带有尺寸信息的PNG图片（100x200）
        byte[] pngWithDimensions = {
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A, // PNG签名
            0x00, 0x00, 0x00, 0x0D, // IHDR块长度
            0x49, 0x48, 0x44, 0x52, // IHDR
            0x00, 0x00, 0x00, 0x64, // 宽度 100
            0x00, 0x00, 0x00, (byte) 0xC8 // 高度 200
        };
        
        // 不包含尺寸信息的检测
        ImageTypeDetector.ImageDetectionResult resultWithoutDimensions = 
            ImageTypeDetector.detectImageTypeAndDimensions(pngWithDimensions, false);
        System.out.println("不包含尺寸: " + resultWithoutDimensions);
        
        // 包含尺寸信息的检测
        ImageTypeDetector.ImageDetectionResult resultWithDimensions = 
            ImageTypeDetector.detectImageTypeAndDimensions(pngWithDimensions, true);
        System.out.println("包含尺寸: " + resultWithDimensions);
        
        if (resultWithDimensions.hasDimensions()) {
            ImageTypeDetector.ImageDimensions dimensions = resultWithDimensions.getDimensions();
            System.out.println("详细尺寸信息: 宽度=" + dimensions.getWidth() + ", 高度=" + dimensions.getHeight());
            System.out.println("尺寸字符串: " + dimensions.toString());
        }
    }
    
    private void demonstrateVariousFormatDimensions() {
        // PNG (100x200)
        byte[] pngData = {
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
            0x00, 0x00, 0x00, 0x64, 0x00, 0x00, 0x00, (byte) 0xC8
        };
        
        // GIF (150x120)
        byte[] gifData = {
            (byte) 0x47, (byte) 0x49, (byte) 0x46, (byte) 0x38, (byte) 0x39, (byte) 0x61, // GIF89a签名
            (byte) 0x96, 0x00, // 宽度 150 (小端字节序)
            0x78, 0x00 // 高度 120 (小端字节序)
        };
        
        // BMP (320x240)
        byte[] bmpData = new byte[26];
        bmpData[0] = 0x42; // 'B'
        bmpData[1] = 0x4D; // 'M'
        // 宽度 320 (小端字节序，从第18个字节开始)
        bmpData[18] = 0x40; // 320 & 0xFF
        bmpData[19] = 0x01; // (320 >> 8) & 0xFF
        bmpData[20] = 0x00;
        bmpData[21] = 0x00;
        // 高度 240 (小端字节序)
        bmpData[22] = (byte) 0xF0; // 240 & 0xFF
        bmpData[23] = 0x00; // (240 >> 8) & 0xFF
        bmpData[24] = 0x00;
        bmpData[25] = 0x00;
        
        // ICO (32x32)
        byte[] icoData = {
            0x00, 0x00, 0x01, 0x00, // ICO签名和类型
            0x01, 0x00, // 图像数量
            0x20, 0x20 // 宽度和高度 (32x32)
        };
        
        // 测试各种格式
        System.out.println("PNG 尺寸: " + detectAndShowDimensions(pngData, "PNG"));
        System.out.println("GIF 尺寸: " + detectAndShowDimensions(gifData, "GIF"));
        System.out.println("BMP 尺寸: " + detectAndShowDimensions(bmpData, "BMP"));
        System.out.println("ICO 尺寸: " + detectAndShowDimensions(icoData, "ICO"));
        
        // 不支持的格式
        byte[] heicData = {
            (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, 
            (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, 
            (byte) 0x68, (byte) 0x65, (byte) 0x69, (byte) 0x63
        };
        System.out.println("HEIC 尺寸: " + detectAndShowDimensions(heicData, "HEIC"));
    }
    
    private String detectAndShowDimensions(byte[] data, String format) {
        ImageTypeDetector.ImageDetectionResult result = 
            ImageTypeDetector.detectImageTypeAndDimensions(data, true);
        
        if (result.isImage() && result.hasDimensions()) {
            return result.getDimensions().toString();
        } else if (result.isImage()) {
            return "无法解析尺寸（格式不支持或数据不足）";
        } else {
            return "不是图片格式";
        }
    }
    
    private void demonstrateRealWorldUsage() {
        System.out.println("实际应用场景示例:");
        
        // 场景1: 图片上传验证（带尺寸检查）
        System.out.println("\n场景1: 图片上传验证（带尺寸检查）");
        byte[] uploadedImage = {
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
            0x00, 0x00, 0x02, 0x00, // 宽度 512
            0x00, 0x00, (byte) 0x01, (byte) 0x80  // 高度 384
        };
        
        ImageTypeDetector.ImageDetectionResult uploadResult = 
            ImageTypeDetector.detectImageTypeAndDimensions(uploadedImage, true);
            
        if (uploadResult.isImage()) {
            System.out.println("✓ 图片格式验证通过: " + uploadResult.getImageType().getName());
            
            if (uploadResult.hasDimensions()) {
                ImageTypeDetector.ImageDimensions dim = uploadResult.getDimensions();
                System.out.println("✓ 图片尺寸: " + dim);
                
                // 尺寸验证示例
                int maxWidth = 1920;
                int maxHeight = 1080;
                int minWidth = 100;
                int minHeight = 100;
                
                if (dim.getWidth() > maxWidth || dim.getHeight() > maxHeight) {
                    System.out.println("⚠ 警告: 图片尺寸超过最大限制 (" + maxWidth + "x" + maxHeight + ")");
                } else if (dim.getWidth() < minWidth || dim.getHeight() < minHeight) {
                    System.out.println("⚠ 警告: 图片尺寸小于最小要求 (" + minWidth + "x" + minHeight + ")");
                } else {
                    System.out.println("✓ 图片尺寸符合要求");
                }
            } else {
                System.out.println("- 无法获取图片尺寸信息");
            }
        } else {
            System.out.println("✗ 文件不是支持的图片格式");
        }
        
        // 场景2: 缩略图生成
        System.out.println("\n场景2: 缩略图生成");
        if (uploadResult.hasDimensions()) {
            ImageTypeDetector.ImageDimensions original = uploadResult.getDimensions();
            int thumbnailMaxSize = 200;
            
            // 计算缩略图尺寸（保持宽高比）
            double ratio = Math.min((double) thumbnailMaxSize / original.getWidth(), 
                                   (double) thumbnailMaxSize / original.getHeight());
            int newWidth = (int) (original.getWidth() * ratio);
            int newHeight = (int) (original.getHeight() * ratio);
            
            System.out.println("原始尺寸: " + original);
            System.out.println("缩略图尺寸: " + newWidth + "x" + newHeight);
            System.out.println("缩放比例: " + String.format("%.2f", ratio));
        }
        
        // 场景3: 图片分类
        System.out.println("\n场景3: 图片分类（根据尺寸）");
        if (uploadResult.hasDimensions()) {
            ImageTypeDetector.ImageDimensions dim = uploadResult.getDimensions();
            String category = categorizeImageBySize(dim);
            System.out.println("图片分类: " + category);
        }
        
        // 场景4: ImageDimensions类的其他用法
        System.out.println("\n场景4: ImageDimensions类功能展示");
        if (uploadResult.hasDimensions()) {
            ImageTypeDetector.ImageDimensions dim1 = uploadResult.getDimensions();
            ImageTypeDetector.ImageDimensions dim2 = new ImageTypeDetector.ImageDimensions(512, 384);
            
            System.out.println("尺寸1: " + dim1);
            System.out.println("尺寸2: " + dim2);
            System.out.println("是否相等: " + dim1.equals(dim2));
            System.out.println("HashCode1: " + dim1.hashCode());
            System.out.println("HashCode2: " + dim2.hashCode());
        }
    }
    
    private String categorizeImageBySize(ImageTypeDetector.ImageDimensions dimensions) {
        int width = dimensions.getWidth();
        int height = dimensions.getHeight();
        int pixels = width * height;
        
        if (pixels >= 1920 * 1080) {
            return "高清图片 (≥1080p)";
        } else if (pixels >= 1280 * 720) {
            return "标清图片 (≥720p)";
        } else if (pixels >= 640 * 480) {
            return "中等尺寸图片 (≥480p)";
        } else if (pixels >= 320 * 240) {
            return "小尺寸图片 (≥240p)";
        } else {
            return "微小图片 (<240p)";
        }
    }
}