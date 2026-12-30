package com.xingcha.mall.file.service;

import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.config.MallProperties;
import com.xingcha.mall.file.vo.UploadedFileView;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 商品封面图片本地存储。
 */
@Service
public class FileStorageService {

    private static final long MAX_IMAGE_SIZE = 2 * 1024 * 1024;
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp"
    );

    private final MallProperties mallProperties;

    public FileStorageService(MallProperties mallProperties) {
        this.mallProperties = mallProperties;
    }

    public UploadedFileView storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "请选择要上传的图片");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(400, "图片大小不能超过 2MB");
        }

        String originalFilename = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename().trim()
                : "image";
        String extension = extensionOf(originalFilename);
        if (extension == null) {
            throw new BusinessException(400, "仅支持 jpg、jpeg、png、webp 图片");
        }
        String contentType = file.getContentType() == null
                ? ""
                : file.getContentType().toLowerCase(Locale.ROOT);
        if (!CONTENT_TYPES.get(extension).equals(contentType)) {
            throw new BusinessException(400, "图片格式与文件扩展名不匹配");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            throw new BusinessException(500, "读取上传文件失败");
        }
        if (!looksLikeImage(extension, bytes)) {
            throw new BusinessException(400, "图片文件内容无效");
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path root = Paths.get(mallProperties.getUploadDir()).toAbsolutePath().normalize();
        Path target = root.resolve(filename).normalize();
        if (!target.startsWith(root)) {
            throw new BusinessException(400, "文件路径无效");
        }
        try {
            Files.createDirectories(root);
            Files.write(target, bytes);
        } catch (IOException exception) {
            throw new BusinessException(500, "保存上传文件失败");
        }
        return new UploadedFileView("/uploads/" + filename, originalFilename, bytes.length);
    }

    private String extensionOf(String filename) {
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return null;
        }
        String extension = filename.substring(index + 1).toLowerCase(Locale.ROOT);
        return CONTENT_TYPES.containsKey(extension) ? extension : null;
    }

    private boolean looksLikeImage(String extension, byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return false;
        }
        return switch (extension) {
            case "jpg", "jpeg" -> bytes.length > 3
                    && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
            case "png" -> bytes.length > 8
                    && (bytes[0] & 0xFF) == 0x89
                    && (bytes[1] & 0xFF) == 0x50
                    && (bytes[2] & 0xFF) == 0x4E
                    && (bytes[3] & 0xFF) == 0x47
                    && (bytes[4] & 0xFF) == 0x0D
                    && (bytes[5] & 0xFF) == 0x0A
                    && (bytes[6] & 0xFF) == 0x1A
                    && (bytes[7] & 0xFF) == 0x0A;
            case "webp" -> bytes.length > 12
                    && bytes[0] == 'R'
                    && bytes[1] == 'I'
                    && bytes[2] == 'F'
                    && bytes[3] == 'F'
                    && bytes[8] == 'W'
                    && bytes[9] == 'E'
                    && bytes[10] == 'B'
                    && bytes[11] == 'P';
            default -> false;
        };
    }
}
