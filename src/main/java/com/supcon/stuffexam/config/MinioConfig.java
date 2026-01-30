package com.supcon.stuffexam.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class MinioConfig {

    @Value("${sup.file.minio.addr}")
    private String endpoint;

    @Value("${sup.file.minio.userName}")
    private String userName;

    @Value("${sup.file.minio.password}")
    private String password;

    @Value("${sup.file.minio.bucket}")
    private String bucket;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
            .endpoint(endpoint)
            .credentials(userName, password)
            .build();
    }
}
