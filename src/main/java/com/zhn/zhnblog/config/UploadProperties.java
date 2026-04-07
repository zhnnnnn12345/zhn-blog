package com.zhn.zhnblog.config;  // 位于 config 包

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "upload")
@Data
public class UploadProperties {
    private String path;       // 存储路径，如 /uploads/avatars/
    private String accessPath; // 访问前缀，如 /avatars/
}