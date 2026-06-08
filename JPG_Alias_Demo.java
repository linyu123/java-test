import com.example.usermanagement.util.ImageTypeDetector;

/**
 * 演示 JPG 别名支持
 */
public class JPG_Alias_Demo {
    public static void main(String[] args) {
        System.out.println("=== JPG vs JPEG 别名支持演示 ===\n");
        
        // 测试别名支持
        System.out.println("1. 类型支持检查:");
        System.out.println("JPEG: " + ImageTypeDetector.isSupportedImageType("JPEG"));
        System.out.println("JPG:  " + ImageTypeDetector.isSupportedImageType("JPG"));
        System.out.println("jpg:  " + ImageTypeDetector.isSupportedImageType("jpg"));
        System.out.println("jpeg: " + ImageTypeDetector.isSupportedImageType("jpeg"));
        
        // 测试实际文件检测
        System.out.println("\n2. 文件头检测结果:");
        byte[] jpegHeader = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};
        
        ImageTypeDetector.ImageDetectionResult result = ImageTypeDetector.detectImageType(jpegHeader);
        System.out.println("检测结果: " + result);
        System.out.println("图片类型: " + result.getImageType().getName());
        
        System.out.println("\n3. 总结:");
        System.out.println("✓ JPG 和 JPEG 是同一种格式");
        System.out.println("✓ 文件头字节完全相同");
        System.out.println("✓ 工具类统一使用 JPEG 作为标准名称");
        System.out.println("✓ isSupportedImageType() 方法支持 JPG 别名");
    }
}