package com.xingcha.mall.file.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.file.service.FileStorageService;
import com.xingcha.mall.file.vo.UploadedFileView;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 管理端商品图片上传接口。
 */
@RestController
@RequestMapping("/api/admin/files")
public class AdminFileController {

    private final FileStorageService fileStorageService;

    public AdminFileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/images")
    public ApiResponse<UploadedFileView> uploadImage(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(fileStorageService.storeImage(file));
    }
}
