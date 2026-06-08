package com.example.usermanagement.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * 图片类型检测工具类
 * 通过分析文件头字节（魔数）来判断文件是否为图片以及图片的具体类型
 */
public class ImageTypeDetector {

    /**
     * 支持的图片类型枚举
     */
    public enum ImageType {
        JPG("JPG", new byte[][]{
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0},
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1},
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE2},
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE3},
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE8},
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xDB}
        }),
        PNG("PNG", new byte[][]{
            {(byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A}
        }),
        GIF("GIF", new byte[][]{
            {(byte) 0x47, (byte) 0x49, (byte) 0x46, (byte) 0x38, (byte) 0x37, (byte) 0x61}, // GIF87a
            {(byte) 0x47, (byte) 0x49, (byte) 0x46, (byte) 0x38, (byte) 0x39, (byte) 0x61}  // GIF89a
        }),
        BMP("BMP", new byte[][]{
            {(byte) 0x42, (byte) 0x4D}
        }),
        WEBP("WEBP", new byte[][]{
            {(byte) 0x52, (byte) 0x49, (byte) 0x46, (byte) 0x46} // 需要结合后续的WEBP标识
        }),
        ICO("ICO", new byte[][]{
            {(byte) 0x00, (byte) 0x00, (byte) 0x01, (byte) 0x00}
        }),
        TIFF("TIFF", new byte[][]{
            {(byte) 0x49, (byte) 0x49, (byte) 0x2A, (byte) 0x00}, // Intel格式
            {(byte) 0x4D, (byte) 0x4D, (byte) 0x00, (byte) 0x2A}  // Motorola格式
        }),
        HEIF("HEIF", new byte[][]{
            {(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, (byte) 0x68, (byte) 0x65, (byte) 0x69, (byte) 0x63}, // HEIC
            {(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x18, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, (byte) 0x68, (byte) 0x65, (byte) 0x69, (byte) 0x63}, // HEIC变体
            {(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, (byte) 0x6D, (byte) 0x69, (byte) 0x66, (byte) 0x31}, // HEIF
            {(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, (byte) 0x6D, (byte) 0x73, (byte) 0x66, (byte) 0x31}, // HEIF序列
            {(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x20, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70, (byte) 0x61, (byte) 0x76, (byte) 0x69, (byte) 0x66}  // AVIF
        });

        private final String name;
        private final byte[][] signatures;

        ImageType(String name, byte[][] signatures) {
            this.name = name;
            this.signatures = signatures;
        }

        public String getName() {
            return name;
        }

        public byte[][] getSignatures() {
            return signatures;
        }
    }

    /**
     * 图片尺寸信息类
     */
    public static class ImageDimensions {
        private final int width;
        private final int height;

        public ImageDimensions(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }

        @Override
        public String toString() {
            return width + "x" + height;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            ImageDimensions that = (ImageDimensions) obj;
            return width == that.width && height == that.height;
        }

        @Override
        public int hashCode() {
            return width * 31 + height;
        }
    }

    /**
     * 图片检测结果类
     */
    public static class ImageDetectionResult {
        private final boolean isImage;
        private final ImageType imageType;
        private final String errorMessage;
        private final ImageDimensions dimensions;

        private ImageDetectionResult(boolean isImage, ImageType imageType, String errorMessage, ImageDimensions dimensions) {
            this.isImage = isImage;
            this.imageType = imageType;
            this.errorMessage = errorMessage;
            this.dimensions = dimensions;
        }

        public static ImageDetectionResult success(ImageType imageType) {
            return new ImageDetectionResult(true, imageType, null, null);
        }

        public static ImageDetectionResult success(ImageType imageType, ImageDimensions dimensions) {
            return new ImageDetectionResult(true, imageType, null, dimensions);
        }

        public static ImageDetectionResult notImage() {
            return new ImageDetectionResult(false, null, null, null);
        }

        public static ImageDetectionResult error(String errorMessage) {
            return new ImageDetectionResult(false, null, errorMessage, null);
        }

        public boolean isImage() {
            return isImage;
        }

        public ImageType getImageType() {
            return imageType;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public ImageDimensions getDimensions() {
            return dimensions;
        }

        public boolean hasDimensions() {
            return dimensions != null;
        }

        public boolean hasError() {
            return errorMessage != null;
        }

        @Override
        public String toString() {
            if (hasError()) {
                return "Error: " + errorMessage;
            }
            if (isImage) {
                String result = "Image Type: " + imageType.getName();
                if (hasDimensions()) {
                    result += ", Dimensions: " + dimensions;
                }
                return result;
            }
            return "Not an image";
        }
    }

    /**
     * 通过文件路径检测图片类型及尺寸
     *
     * @param filePath 文件路径
     * @param includeDimensions 是否包含尺寸信息
     * @return 检测结果
     */
    public static ImageDetectionResult detectImageTypeAndDimensions(String filePath, boolean includeDimensions) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return ImageDetectionResult.error("文件路径不能为空");
        }

        return detectImageTypeAndDimensions(new File(filePath), includeDimensions);
    }

    /**
     * 通过File对象检测图片类型及尺寸
     *
     * @param file 文件对象
     * @param includeDimensions 是否包含尺寸信息
     * @return 检测结果
     */
    public static ImageDetectionResult detectImageTypeAndDimensions(File file, boolean includeDimensions) {
        if (file == null) {
            return ImageDetectionResult.error("文件对象不能为null");
        }

        if (!file.exists()) {
            return ImageDetectionResult.error("文件不存在: " + file.getPath());
        }

        if (!file.isFile()) {
            return ImageDetectionResult.error("不是一个文件: " + file.getPath());
        }

        if (file.length() == 0) {
            return ImageDetectionResult.error("文件为空: " + file.getPath());
        }

        try {
            return detectImageTypeAndDimensions(Files.readAllBytes(file.toPath()), includeDimensions);
        } catch (IOException e) {
            return ImageDetectionResult.error("读取文件失败: " + e.getMessage());
        }
    }

    /**
     * 通过Path对象检测图片类型及尺寸
     *
     * @param path 文件路径对象
     * @param includeDimensions 是否包含尺寸信息
     * @return 检测结果
     */
    public static ImageDetectionResult detectImageTypeAndDimensions(Path path, boolean includeDimensions) {
        if (path == null) {
            return ImageDetectionResult.error("路径对象不能为null");
        }

        return detectImageTypeAndDimensions(path.toFile(), includeDimensions);
    }

    /**
     * 通过字节数组检测图片类型及尺寸
     *
     * @param fileBytes 文件字节数组
     * @param includeDimensions 是否包含尺寸信息
     * @return 检测结果
     */
    public static ImageDetectionResult detectImageTypeAndDimensions(byte[] fileBytes, boolean includeDimensions) {
        if (fileBytes == null || fileBytes.length == 0) {
            return ImageDetectionResult.error("文件内容为空");
        }

        // 先检测图片类型
        for (ImageType imageType : ImageType.values()) {
            if (matchesImageType(fileBytes, imageType)) {
                if (includeDimensions) {
                    ImageDimensions dimensions = extractDimensions(fileBytes, imageType);
                    return ImageDetectionResult.success(imageType, dimensions);
                } else {
                    return ImageDetectionResult.success(imageType);
                }
            }
        }

        return ImageDetectionResult.notImage();
    }

    /**
     * 修改原有的 detectImageType 方法以保持兼容性
     */
    public static ImageDetectionResult detectImageType(String filePath) {
        return detectImageTypeAndDimensions(filePath, false);
    }

    public static ImageDetectionResult detectImageType(File file) {
        return detectImageTypeAndDimensions(file, false);
    }

    public static ImageDetectionResult detectImageType(Path path) {
        return detectImageTypeAndDimensions(path, false);
    }

    public static ImageDetectionResult detectImageType(InputStream inputStream) {
        if (inputStream == null) {
            return ImageDetectionResult.error("输入流不能为null");
        }

        try {
            // 读取足够的字节来检测所有图片格式（HEIF需要更多字节）
            byte[] header = new byte[20];
            int bytesRead = inputStream.read(header);
            
            if (bytesRead <= 0) {
                return ImageDetectionResult.error("无法读取文件内容");
            }

            // 创建一个包含实际读取字节数的数组
            byte[] actualHeader = Arrays.copyOf(header, bytesRead);
            return detectImageType(actualHeader);
            
        } catch (IOException e) {
            return ImageDetectionResult.error("读取输入流失败: " + e.getMessage());
        }
    }

    public static ImageDetectionResult detectImageType(byte[] fileBytes) {
        return detectImageTypeAndDimensions(fileBytes, false);
    }

    /**
     * 提取图片尺寸信息
     *
     * @param fileBytes 文件字节数组
     * @param imageType 图片类型
     * @return 图片尺寸，如果无法解析则返回null
     */
    private static ImageDimensions extractDimensions(byte[] fileBytes, ImageType imageType) {
        try {
            switch (imageType) {
                case JPG:
                    return extractJpegDimensions(fileBytes);
                case PNG:
                    return extractPngDimensions(fileBytes);
                case GIF:
                    return extractGifDimensions(fileBytes);
                case BMP:
                    return extractBmpDimensions(fileBytes);
                case WEBP:
                    return extractWebpDimensions(fileBytes);
                case TIFF:
                    return extractTiffDimensions(fileBytes);
                case ICO:
                    return extractIcoDimensions(fileBytes);
                case HEIF:
                    // HEIF/HEIC 格式较复杂，暂时不支持解析尺寸
                    return null;
                default:
                    return null;
            }
        } catch (Exception e) {
            // 如果解析失败，返回null而不是抛出异常
            return null;
        }
    }

    /**
     * 解析JPEG图片尺寸
     */
    private static ImageDimensions extractJpegDimensions(byte[] fileBytes) {
        if (fileBytes.length < 4) return null;
        
        int pos = 2; // 跳过 SOI 标记 (0xFFD8)
        
        while (pos < fileBytes.length - 8) {
            // 寻找段标记
            if ((fileBytes[pos] & 0xFF) != 0xFF) {
                return null;
            }
            
            int marker = fileBytes[pos + 1] & 0xFF;
            
            // SOF 段 (Start of Frame)
            if ((marker >= 0xC0 && marker <= 0xC3) || 
                (marker >= 0xC5 && marker <= 0xC7) || 
                (marker >= 0xC9 && marker <= 0xCB) || 
                (marker >= 0xCD && marker <= 0xCF)) {
                
                if (pos + 9 < fileBytes.length) {
                    int height = ((fileBytes[pos + 5] & 0xFF) << 8) | (fileBytes[pos + 6] & 0xFF);
                    int width = ((fileBytes[pos + 7] & 0xFF) << 8) | (fileBytes[pos + 8] & 0xFF);
                    return new ImageDimensions(width, height);
                }
            }
            
            // 获取段长度
            if (pos + 3 < fileBytes.length) {
                int segmentLength = ((fileBytes[pos + 2] & 0xFF) << 8) | (fileBytes[pos + 3] & 0xFF);
                pos += 2 + segmentLength;
            } else {
                break;
            }
        }
        
        return null;
    }

    /**
     * 解析PNG图片尺寸
     */
    private static ImageDimensions extractPngDimensions(byte[] fileBytes) {
        if (fileBytes.length < 24) return null;
        
        // PNG文件的IHDR块从字节16开始
        // 宽度在字节16-19，高度在字节20-23
        int width = ((fileBytes[16] & 0xFF) << 24) | 
                   ((fileBytes[17] & 0xFF) << 16) | 
                   ((fileBytes[18] & 0xFF) << 8) | 
                   (fileBytes[19] & 0xFF);
        
        int height = ((fileBytes[20] & 0xFF) << 24) | 
                    ((fileBytes[21] & 0xFF) << 16) | 
                    ((fileBytes[22] & 0xFF) << 8) | 
                    (fileBytes[23] & 0xFF);
        
        return new ImageDimensions(width, height);
    }

    /**
     * 解析GIF图片尺寸
     */
    private static ImageDimensions extractGifDimensions(byte[] fileBytes) {
        if (fileBytes.length < 10) return null;
        
        // GIF尺寸信息从字节6开始，小端字节序
        int width = (fileBytes[7] & 0xFF) << 8 | (fileBytes[6] & 0xFF);
        int height = (fileBytes[9] & 0xFF) << 8 | (fileBytes[8] & 0xFF);
        
        return new ImageDimensions(width, height);
    }

    /**
     * 解析BMP图片尺寸
     */
    private static ImageDimensions extractBmpDimensions(byte[] fileBytes) {
        if (fileBytes.length < 26) return null;
        
        // BMP尺寸信息从字节18开始，小端字节序
        int width = ((fileBytes[21] & 0xFF) << 24) | 
                   ((fileBytes[20] & 0xFF) << 16) | 
                   ((fileBytes[19] & 0xFF) << 8) | 
                   (fileBytes[18] & 0xFF);
        
        int height = ((fileBytes[25] & 0xFF) << 24) | 
                    ((fileBytes[24] & 0xFF) << 16) | 
                    ((fileBytes[23] & 0xFF) << 8) | 
                    (fileBytes[22] & 0xFF);
        
        return new ImageDimensions(width, Math.abs(height)); // BMP高度可能为负数
    }

    /**
     * 解析WEBP图片尺寸
     */
    private static ImageDimensions extractWebpDimensions(byte[] fileBytes) {
        if (fileBytes.length < 30) return null;
        
        // 检查WEBP格式类型
        if (fileBytes.length >= 15) {
            // VP8 (Simple WebP)
            if (fileBytes[12] == 'V' && fileBytes[13] == 'P' && fileBytes[14] == '8' && fileBytes[15] == ' ') {
                if (fileBytes.length >= 30) {
                    int width = ((fileBytes[27] & 0xFF) << 8) | (fileBytes[26] & 0xFF);
                    int height = ((fileBytes[29] & 0xFF) << 8) | (fileBytes[28] & 0xFF);
                    return new ImageDimensions(width & 0x3FFF, height & 0x3FFF);
                }
            }
            // VP8L (Lossless WebP)
            else if (fileBytes[12] == 'V' && fileBytes[13] == 'P' && fileBytes[14] == '8' && fileBytes[15] == 'L') {
                if (fileBytes.length >= 25) {
                    int data = ((fileBytes[24] & 0xFF) << 24) | 
                              ((fileBytes[23] & 0xFF) << 16) | 
                              ((fileBytes[22] & 0xFF) << 8) | 
                              (fileBytes[21] & 0xFF);
                    int width = (data & 0x3FFF) + 1;
                    int height = ((data >> 14) & 0x3FFF) + 1;
                    return new ImageDimensions(width, height);
                }
            }
        }
        
        return null;
    }

    /**
     * 解析TIFF图片尺寸
     */
    private static ImageDimensions extractTiffDimensions(byte[] fileBytes) {
        if (fileBytes.length < 8) return null;
        
        // 判断字节序
        boolean littleEndian = fileBytes[0] == 0x49 && fileBytes[1] == 0x49;
        
        // 获取第IFD的偏移量
        int ifdOffset;
        if (littleEndian) {
            ifdOffset = (fileBytes[7] & 0xFF) << 24 | 
                       (fileBytes[6] & 0xFF) << 16 | 
                       (fileBytes[5] & 0xFF) << 8 | 
                       (fileBytes[4] & 0xFF);
        } else {
            ifdOffset = (fileBytes[4] & 0xFF) << 24 | 
                       (fileBytes[5] & 0xFF) << 16 | 
                       (fileBytes[6] & 0xFF) << 8 | 
                       (fileBytes[7] & 0xFF);
        }
        
        // TIFF解析较为复杂，这里只做简单处理
        // 实际应用中建议使用专门的TIFF解析库
        return null;
    }

    /**
     * 解析ICO图片尺寸
     */
    private static ImageDimensions extractIcoDimensions(byte[] fileBytes) {
        if (fileBytes.length < 8) return null;
        
        // ICO文件的第一个图标尺寸信息在字节6-7
        int width = fileBytes[6] & 0xFF;
        int height = fileBytes[7] & 0xFF;
        
        // ICO中0表示256像素
        if (width == 0) width = 256;
        if (height == 0) height = 256;
        
        return new ImageDimensions(width, height);
    }
    private static boolean matchesImageType(byte[] fileBytes, ImageType imageType) {
        for (byte[] signature : imageType.getSignatures()) {
            if (matchesSignature(fileBytes, signature)) {
                // 对于WEBP，需要额外检查
                if (imageType == ImageType.WEBP) {
                    return isWebP(fileBytes);
                }
                // 对于HEIF，需要额外检查
                if (imageType == ImageType.HEIF) {
                    return isHEIF(fileBytes);
                }
                return true;
            }
        }
        return false;
    }

    /**
     * 检查字节数组是否匹配指定的签名
     *
     * @param fileBytes 文件字节数组
     * @param signature 签名字节数组
     * @return 是否匹配
     */
    private static boolean matchesSignature(byte[] fileBytes, byte[] signature) {
        if (fileBytes.length < signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {
            if (fileBytes[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * 专门检测WEBP格式
     * WEBP格式的完整签名：RIFF....WEBP
     *
     * @param fileBytes 文件字节数组
     * @return 是否为WEBP格式
     */
    private static boolean isWebP(byte[] fileBytes) {
        if (fileBytes.length < 12) {
            return false;
        }

        // 检查RIFF签名
        if (!(fileBytes[0] == 0x52 && fileBytes[1] == 0x49 && 
              fileBytes[2] == 0x46 && fileBytes[3] == 0x46)) {
            return false;
        }

        // 检查WEBP签名（位置8-11）
        return fileBytes[8] == 0x57 && fileBytes[9] == 0x45 && 
               fileBytes[10] == 0x42 && fileBytes[11] == 0x50;
    }

    /**
     * 专门检测HEIF格式
     * HEIF格式的签名比较复杂，需要检查ftyp box和品牌标识
     *
     * @param fileBytes 文件字节数组
     * @return 是否为HEIF格式
     */
    private static boolean isHEIF(byte[] fileBytes) {
        if (fileBytes.length < 12) {
            return false;
        }

        // 检查是否以ftyp box开头（位置4-7）
        if (!(fileBytes[4] == 0x66 && fileBytes[5] == 0x74 && 
              fileBytes[6] == 0x79 && fileBytes[7] == 0x70)) {
            return false;
        }

        // 检查品牌标识（位置8-11）
        // HEIC: "heic"
        if (fileBytes[8] == 0x68 && fileBytes[9] == 0x65 && 
            fileBytes[10] == 0x69 && fileBytes[11] == 0x63) {
            return true;
        }
        
        // HEIF: "mif1" (主要品牌)
        if (fileBytes[8] == 0x6D && fileBytes[9] == 0x69 && 
            fileBytes[10] == 0x66 && fileBytes[11] == 0x31) {
            return true;
        }
        
        // HEIF sequence: "msf1"
        if (fileBytes[8] == 0x6D && fileBytes[9] == 0x73 && 
            fileBytes[10] == 0x66 && fileBytes[11] == 0x31) {
            return true;
        }
        
        // AVIF: "avif"
        if (fileBytes[8] == 0x61 && fileBytes[9] == 0x76 && 
            fileBytes[10] == 0x69 && fileBytes[11] == 0x66) {
            return true;
        }

        return false;
    }

    /**
     * 获取支持的图片类型列表
     *
     * @return 支持的图片类型数组
     */
    public static ImageType[] getSupportedImageTypes() {
        return ImageType.values();
    }

    /**
     * 检查是否支持指定的图片类型
     *
     * @param typeName 类型名称
     * @return 是否支持
     */
    public static boolean isSupportedImageType(String typeName) {
        if (typeName == null || typeName.trim().isEmpty()) {
            return false;
        }

        String normalizedName = typeName.trim().toUpperCase();
        
        // 特殊处理别名
        if ("HEIC".equals(normalizedName)) {
            normalizedName = "HEIF"; // HEIC是HEIF的别名
        } else if ("JPG".equals(normalizedName)) {
            normalizedName = "JPEG"; // JPG是JPEG的别名
        }
        
        for (ImageType imageType : ImageType.values()) {
            if (imageType.getName().equals(normalizedName)) {
                return true;
            }
        }
        return false;
    }
}