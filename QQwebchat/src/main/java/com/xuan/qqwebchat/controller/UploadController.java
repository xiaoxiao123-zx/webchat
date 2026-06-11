package com.xuan.qqwebchat.controller;

import com.xuan.qqwebchat.pojo.Result;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error(400, "文件为空");
        }

        // 仅允许图片
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error(400, "仅支持图片格式");
        }

        // 生成唯一文件名
        String ext = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID().toString() + ext;

        // 确保目录存在 (解析为绝对路径)
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(dir)) Files.createDirectories(dir);

        // 保存
        File dest = dir.resolve(filename).toFile();
        file.transferTo(dest);

        Map<String, String> data = new HashMap<>();
        data.put("url", "/uploads/" + filename);
        return Result.success(data);
    }

    private String getExtension(String name) {
        if (name == null || !name.contains(".")) return ".png";
        return name.substring(name.lastIndexOf('.'));
    }
}
