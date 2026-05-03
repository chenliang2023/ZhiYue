// src/main/java/com/example/demo/service/OssService.java
package com.example.demo.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Service
public class OssService {

    private final OSS ossClient;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    @Value("${aliyun.oss.base-url:}")
    private String baseUrl;

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    public OssService(OSS ossClient) {
        this.ossClient = ossClient;
    }

    public String uploadAvatar(MultipartFile file) throws Exception {
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String lower = original.toLowerCase();
        String ext = ".jpg";
        if (lower.endsWith(".png")) ext = ".png";
        else if (lower.endsWith(".jpeg")) ext = ".jpg";
        else if (lower.endsWith(".jpg")) ext = ".jpg";

        String objectName = "avatars/" + UUID.randomUUID().toString() + ext;

        try (InputStream is = file.getInputStream()) {
            ObjectMetadata meta = new ObjectMetadata();
            meta.setContentLength(file.getSize());
            meta.setContentType(file.getContentType() == null ? ("image/" + ext.replace(".", "")) : file.getContentType());
            ossClient.putObject(bucketName, objectName, is, meta);
        }

        if (baseUrl != null && !baseUrl.isEmpty()) {
            if (baseUrl.endsWith("/")) {
                return baseUrl + objectName;
            } else {
                return baseUrl + "/" + objectName;
            }
        } else {
            String cleanEndpoint = endpoint;
            if (cleanEndpoint.startsWith("http://")) cleanEndpoint = cleanEndpoint.substring(7);
            else if (cleanEndpoint.startsWith("https://")) cleanEndpoint = cleanEndpoint.substring(8);
            return "https://" + bucketName + "." + cleanEndpoint + "/" + objectName;
        }
    }
}
