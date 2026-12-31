package org.xyc.clothes.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.xyc.clothes.common.exception.BizException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;

/**
 * 衣服图片保存到本地目录，并按相对路径读取。
 *
 * @author xuyachang
 * @date 2026-12-31
 */
@Component
public class ItemImageStore {

    private final File rootDir;

    public ItemImageStore(@Value("${clothes.image-dir:data/item-images}") String imageDir) {
        this.rootDir = new File(imageDir).getAbsoluteFile();
        if (!this.rootDir.exists() && !this.rootDir.mkdirs()) {
            throw new IllegalStateException("无法创建衣服图片目录");
        }
    }

    public String save(Long userId, Long itemId, MultipartFile image) {
        String extension = checkImage(image);
        File dir = new File(rootDir, String.valueOf(userId));
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException("图片保存失败");
        }
        String relativePath = userId + "/" + itemId + "." + extension;
        File target = new File(rootDir, relativePath);
        try {
            Files.copy(image.getInputStream(), target.toPath());
        } catch (IOException ex) {
            throw new BizException("图片保存失败");
        }
        return relativePath.replace('\\', '/');
    }

    public File resolve(String relativePath) {
        if (relativePath == null || relativePath.trim().isEmpty()) {
            return null;
        }
        File file = new File(rootDir, relativePath);
        try {
            String root = rootDir.getCanonicalPath();
            String path = file.getCanonicalPath();
            if (!path.startsWith(root + File.separator) && !path.equals(root)) {
                return null;
            }
        } catch (IOException ex) {
            return null;
        }
        return file.isFile() ? file : null;
    }

    public String contentType(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        if (name.endsWith(".png")) {
            return "image/png";
        }
        if (name.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    public byte[] readBytes(String relativePath) {
        File file = resolve(relativePath);
        if (file == null) {
            return null;
        }
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException ex) {
            return null;
        }
    }

    private String checkImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new BizException("请选择图片");
        }
        String name = image.getOriginalFilename();
        if (name == null) {
            throw new BizException("图片只支持 jpg、png、webp");
        }
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "jpg";
        }
        if (lower.endsWith(".png")) {
            return "png";
        }
        if (lower.endsWith(".webp")) {
            return "webp";
        }
        throw new BizException("图片只支持 jpg、png、webp");
    }
}
