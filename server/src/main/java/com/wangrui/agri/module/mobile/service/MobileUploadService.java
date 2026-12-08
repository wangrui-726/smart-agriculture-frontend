package com.wangrui.agri.module.mobile.service;

import com.wangrui.agri.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 移动端图片上传：限制图片类型与大小，保存到独立目录，防止伪造扩展名
 */
@Service
public class MobileUploadService {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_SIZE = 2 * 1024 * 1024L;

    private final Path root;

    public MobileUploadService(@Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public Map<String, Object> save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的图片", 400);
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException("单张照片不能超过 2MB", 400);
        }
        String contentType = file.getContentType() == null
                ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new BizException("仅支持 JPEG、PNG、WebP 格式图片", 400);
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            throw new BizException("图片读取失败", 400);
        }
        if (!matchesMagic(bytes, contentType)) {
            throw new BizException("图片内容与声明格式不一致", 400);
        }

        String extension = contentType.equals("image/png") ? ".png"
                : contentType.equals("image/webp") ? ".webp" : ".jpg";
        String filename = UUID.randomUUID().toString().replace("-", "") + extension;
        try {
            Files.createDirectories(root);
            Files.write(root.resolve(filename), bytes);
        } catch (IOException exception) {
            throw new BizException("图片保存失败");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("url", "/uploads/" + filename);
        result.put("name", filename);
        result.put("size", bytes.length);
        result.put("contentType", contentType);
        return result;
    }

    private boolean matchesMagic(byte[] bytes, String contentType) {
        if (bytes.length < 12) {
            return false;
        }
        if ("image/jpeg".equals(contentType)) {
            return (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF;
        }
        if ("image/png".equals(contentType)) {
            return (bytes[0] & 0xFF) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G';
        }
        return bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
    }
}
