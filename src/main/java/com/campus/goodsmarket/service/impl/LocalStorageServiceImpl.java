package com.campus.goodsmarket.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.campus.goodsmarket.service.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;

@Service
public class LocalStorageServiceImpl implements StorageService {

    private static final Logger logger = LoggerFactory.getLogger(LocalStorageServiceImpl.class);

    @Value("${storage.local.path}")
    private String uploadPath;

    @Value("${storage.local.url-prefix}")
    private String urlPrefix;

    @PostConstruct
    public void init() {
        File dir = new File(uploadPath).getAbsoluteFile();
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            logger.info("创建上传目录: {}, 结果: {}", dir.getAbsolutePath(), created);
        }
    }

    @Override
    public String upload(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extName = ".jpg";
        if (originalFilename != null && originalFilename.contains(".")) {
            extName = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = IdUtil.simpleUUID() + extName;
        
        File destDir = new File(uploadPath).getAbsoluteFile();
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        
        File destFile = new File(destDir, fileName);
        logger.info("上传文件: 原始文件名={}, 目标文件={}", originalFilename, destFile.getAbsolutePath());
        
        try {
            file.transferTo(destFile);
            logger.info("文件上传成功: {}, 大小={}KB", destFile.getAbsolutePath(), file.getSize() / 1024);
        } catch (IOException e) {
            logger.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
        return urlPrefix + fileName;
    }

    @Override
    public void delete(String fileName) {
        if (fileName.startsWith(urlPrefix)) {
            fileName = fileName.substring(urlPrefix.length());
        }
        File file = new File(uploadPath, fileName);
        if (file.exists()) {
            file.delete();
        }
    }
}
