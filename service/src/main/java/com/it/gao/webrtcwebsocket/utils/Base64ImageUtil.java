package com.it.gao.webrtcwebsocket.utils;


import org.springframework.util.Base64Utils;

import java.io.*;
import java.util.UUID;

/**
 * Base64图片工具类
 */
public class Base64ImageUtil {

    /**
     * Base64转图片文件
     *
     * @param base64Str Base64字符串
     * @param savePath  保存路径，如：/path/to/image.jpg
     * @return 是否保存成功
     */
    public static boolean base64ToImage(String base64Str, String savePath) {
        if (base64Str == null || savePath == null) {
            return false;
        }

        try {
            // 去掉base64前缀 data:image/jpeg;base64,
            String base64Data = base64Str;
            if (base64Str.contains(",")) {
                base64Data = base64Str.split(",")[1];
            }
            // 解码
            byte[] bytes = Base64Utils.decodeFromString(base64Data);
            // 调整异常数据
            for (int i = 0; i < bytes.length; ++i) {
                if (bytes[i] < 0) {
                    bytes[i] += 256;
                }
            }

            // 创建目录
            File file = new File(savePath);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            // 写入文件
            try (OutputStream out = new FileOutputStream(savePath)) {
                out.write(bytes);
                out.flush();
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Base64转图片文件（自动生成文件名）
     *
     * @param base64Str Base64字符串
     * @param saveDir   保存目录
     * @return 生成的文件路径，失败返回null
     */
    public static String base64ToImage(Object base64Str, String saveDir, String fileName) {
        try {
            // 解析Base64图片数据
            String base64 = String.valueOf(base64Str);
            Base64ImageInfo imageInfo = parseBase64Image(base64);
            if (imageInfo == null) {
                return null;
            }

            // 生成文件名
            String finalFileName = fileName;
            if (finalFileName == null || finalFileName.isEmpty()) {
                finalFileName = UUID.randomUUID().toString();
            }

            // 添加文件扩展名
            if (!finalFileName.contains(".")) {
                finalFileName += "." + imageInfo.getExtension();
            }

            // 完整的保存路径
            String savePath = saveDir + "/" + finalFileName;

            // 保存文件
            if (!base64ToImage(base64, savePath)) {
                return null;
            }
            /*return savePath;*/
            savePath = savePath.substring(savePath.indexOf('/'));
            return savePath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 解析Base64图片信息
     */
    private static Base64ImageInfo parseBase64Image(String base64Str) {
        try {
            Base64ImageInfo imageInfo = new Base64ImageInfo();

            // 处理Base64字符串
            String base64Data = base64Str;
            String imageType = "";

            // 解析图片类型
            if (base64Str.contains(",")) {
                String[] parts = base64Str.split(",");
                if (parts[0].contains("image/")) {
                    imageType = parts[0].split("image/")[1].split(";")[0];
                }
                base64Data = parts[1];
            }

            // 设置文件扩展名
            switch (imageType.toLowerCase()) {
                case "jpeg":
                case "jpg":
                    imageInfo.setExtension("jpg");
                    break;
                case "png":
                    imageInfo.setExtension("png");
                    break;
                case "gif":
                    imageInfo.setExtension("gif");
                    break;
                case "webp":
                    imageInfo.setExtension("webp");
                    break;
                default:
                    imageInfo.setExtension("jpg"); // 默认jpg
            }

            // 解码Base64数据
            imageInfo.setData(Base64Utils.decodeFromString(base64Data));

            return imageInfo;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 图片文件转Base64
     *
     * @param imagePath 图片路径
     * @return Base64字符串，失败返回null
     */
    public static String imageToBase64(String imagePath) {
        if (imagePath == null) {
            return null;
        }

        try {
            File file = new File(imagePath);
            if (!file.exists()) {
                return null;
            }

            byte[] bytes;
            try (InputStream in = new FileInputStream(file)) {
                bytes = new byte[in.available()];
                in.read(bytes);
            }

            return Base64Utils.encodeToString(bytes);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 检查字符串是否为Base64图片
     *
     * @param base64Str Base64字符串
     * @return 是否为Base64图片
     */
    public static boolean isBase64Image(String base64Str) {
        if (base64Str == null || base64Str.isEmpty()) {
            return false;
        }

        try {
            // 检查是否包含base64图片头
            if (base64Str.contains(",")) {
                String header = base64Str.split(",")[0];
                return header.contains("image/jpeg")
                        || header.contains("image/png")
                        || header.contains("image/gif")
                        || header.contains("image/webp");
            }

            // 尝试解码
            byte[] bytes = Base64Utils.decodeFromString(base64Str);
            return bytes != null && bytes.length > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取Base64图片大小（字节）
     *
     * @param base64Str Base64字符串
     * @return 图片大小，-1表示获取失败
     */
    public static long getBase64ImageSize(String base64Str) {
        if (base64Str == null || base64Str.isEmpty()) {
            return -1;
        }

        try {
            String base64Data = base64Str;
            if (base64Str.contains(",")) {
                base64Data = base64Str.split(",")[1];
            }

            byte[] bytes = Base64Utils.decodeFromString(base64Data);
            return bytes.length;
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Base64图片信息类
     */
    private static class Base64ImageInfo {
        private byte[] data;
        private String extension;

        public byte[] getData() {
            return data;
        }

        public void setData(byte[] data) {
            this.data = data;
        }

        public String getExtension() {
            return extension;
        }

        public void setExtension(String extension) {
            this.extension = extension;
        }
    }
}