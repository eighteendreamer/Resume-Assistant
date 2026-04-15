package cn.pantoria.server.service;

import io.minio.*;
import io.minio.http.Method;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

@Service
public class MinioService {

    private static final Logger logger = LoggerFactory.getLogger(MinioService.class);

    @Resource
    private io.minio.MinioClient minioClient;

    @Resource
    private cn.pantoria.server.config.MinioConfig minioConfig;

    /**
     * 上传文件到 MinIO
     *
     * @param file 文件
     * @return 文件访问 URL
     */
    public String uploadFile(MultipartFile file) throws Exception {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 构建对象名：使用时间戳+原始文件名避免冲突
        String objectName = System.currentTimeMillis() + "_" + originalFilename;

        // 确保桶存在
        ensureBucketExists();

        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            logger.info("文件上传成功: {}", objectName);
        }

        return getFileUrl(objectName);
    }

    /**
     * 获取文件的预签名访问 URL（7 天有效期）
     */
    public String getFileUrl(String objectName) throws Exception {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(minioConfig.getBucket())
                        .object(objectName)
                        .expiry(7, TimeUnit.DAYS)
                        .build()
        );
    }

    /**
     * 删除 MinIO 中的文件
     */
    public boolean deleteFile(String objectName) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(minioConfig.getBucket())
                        .object(objectName)
                        .build()
        );
        logger.info("文件删除成功: {}", objectName);
        return true;
    }

    /**
     * 从完整 URL 中提取对象名称
     */
    public String extractObjectNameFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        int queryIndex = url.indexOf("?");
        String cleanUrl = queryIndex >= 0 ? url.substring(0, queryIndex) : url;
        int lastSlashIndex = cleanUrl.lastIndexOf("/");
        if (lastSlashIndex >= 0 && lastSlashIndex < cleanUrl.length() - 1) {
            return cleanUrl.substring(lastSlashIndex + 1);
        }
        return cleanUrl;
    }

    private void ensureBucketExists() throws Exception {
        boolean bucketExists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(minioConfig.getBucket()).build()
        );
        if (!bucketExists) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(minioConfig.getBucket()).region(minioConfig.getRegion()).build()
            );
            logger.info("创建 Bucket 成功: {}", minioConfig.getBucket());
        }
    }
}
