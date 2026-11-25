package com.community.controller;

import com.community.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器 - 文件保存到D盘根目录
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 文件上传接口
     * @param file 上传的文件
     * @return 文件访问路径
     */
    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        // 获取文件后缀名
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        // 使用UUID生成唯一文件名，防止重名
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        // 确保上传目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 保存文件
        File dest = new File(uploadPath + fileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
        // 返回文件的访问路径
        String url = "/upload/" + fileName;
        return Result.success("上传成功", url);
    }
}
