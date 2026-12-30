package com.xingcha.mall.file.vo;

/**
 * 已上传文件信息。
 */
public record UploadedFileView(String url, String originalFilename, long size) {
}
