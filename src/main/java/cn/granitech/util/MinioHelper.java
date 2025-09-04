package cn.granitech.util;

import cn.granitech.exception.ServiceException;
import cn.granitech.web.pojo.application.CloudStorageSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.util.ObjectUtil;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import okhttp3.OkHttpClient;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * MinIO工具类
 */
@Component
public class MinioHelper {
    // 注入配置值
    @Value("${upload.img-dir}")
    private String imgDir;

    @Value("${upload.file-dir}")
    private String fileDir;
    private static final Logger log = LoggerFactory.getLogger(MinioHelper.class);
    private static SystemSetting systemSetting = null;
    private static final String HTTP_PREFIX = "http://";
    private static final String HTTPS_PREFIX = "https://";
    // 静态变量保存注入的值（供静态方法使用）
    private static String staticImgDir;
    private static String staticFileDir;

    // 初始化静态变量
    @PostConstruct
    public void init() {
        staticImgDir = this.imgDir;
        staticFileDir = this.fileDir;
    }
    public static String getStaticImgDir() {
        return staticImgDir;
    }

    public static String getStaticFileDir() {
        return staticFileDir;
    }

    /**
     * 获取MinIO上传令牌（预签名URL，用于上传）
     * @param fileName 文件名（包含扩展名）
     * @param isImage 是否为图片（决定上传到img-dir还是file-dir）
     */
    public static String getUploadUrl(String fileName, boolean isImage) {
        try {
            CloudStorageSetting setting = getCloudStorageSetting();
            MinioClient client = getMinioClient();
            String bucket = getBucket();

            // 生成带目录的对象键（如 "img-upload-dir/xxx.jpg"）
            String objectKey = getObjectKey(fileName, isImage);

            // 生成预签名上传URL（PUT方法）
            return client.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(bucket)
                            .object(objectKey)
                            .expiry(60, TimeUnit.MINUTES)
                            .build()
            );
        } catch (Exception e) {
            log.error("生成MinIO上传URL失败", e);
            throw new ServiceException("生成上传链接失败：" + e.getMessage());
        }
    }

    public static String getObjectKey(String fileName, boolean isImage) {
        // 1. 选择目录（图片用默认图片目录，文件用默认文件目录）
        String baseDir = isImage ? staticImgDir : staticFileDir;

        // 2. 处理目录格式：确保以斜杠结尾
        if (StringUtils.isNotBlank(baseDir) && !baseDir.endsWith("/")) {
            baseDir += "/";
        }

        // 3. 生成唯一文件名（保留原扩展名）
        String uniqueFileName = generateUniqueKey(fileName);

        // 4. 拼接完整对象键（目录 + 唯一文件名）
        return baseDir + uniqueFileName;
    }

    /**
     * 获取MinIO客户端实例
     */
    public static MinioClient getMinioClient() {
        try {
            CloudStorageSetting setting = getCloudStorageSetting();

            // 验证 endpoint
            String endpoint = setting.getEndpoint();
            validateEndpoint(endpoint);

            // 验证凭证
            String accessKey = setting.getAccessKey();
            String secretKey = setting.getSecretKey();

            if (accessKey == null || secretKey == null) {
                throw new IllegalArgumentException("AccessKey 或 SecretKey 不能为空");
            }

            // 构建客户端
            return MinioClient.builder()
                    .endpoint(endpoint)
                    .credentials(accessKey, secretKey)
                    .build();
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("MinIO 客户端初始化失败: " + e.getMessage(), e);
        }
    }

    public static void validateEndpoint(String endpoint) {
        if (endpoint == null) {
            throw new IllegalArgumentException("Endpoint 不能为空");
        }
        if (!endpoint.startsWith("http://") && !endpoint.startsWith("https://")) {
            throw new IllegalArgumentException("Endpoint 必须以 http:// 或 https:// 开头");
        }
        String hostPort = endpoint.substring(endpoint.indexOf("//") + 2);
        if (!hostPort.contains(":")) {
            throw new IllegalArgumentException("Endpoint 必须包含端口号");
        }
    }

    /**
     * 获取云存储配置（与七牛逻辑一致）
     */
    public static CloudStorageSetting getCloudStorageSetting() {
        if (ObjectUtil.isNull(systemSetting)) {
            systemSetting = SpringHelper.getBean(SystemSetting.class);
        }
        if (ObjectUtil.isNull(systemSetting)) {
            throw new ServiceException("云存储配置信息获取失败！");
        }
        CloudStorageSetting cloudStorageSetting = systemSetting.getCloudStorageSetting();
        if (ObjectUtil.isNull(cloudStorageSetting)) {
            throw new ServiceException("云存储配置信息获取失败！");
        }
        // 校验MinIO必填配置（endpoint替代七牛的host）
        if (StringUtils.isBlank(cloudStorageSetting.getAccessKey()) || StringUtils.isBlank(cloudStorageSetting.getSecretKey()) ||
                StringUtils.isBlank(cloudStorageSetting.getBucket()) || StringUtils.isBlank(cloudStorageSetting.getEndpoint())) {
            throw new ServiceException("MinIO配置信息异常（endpoint/bucket/accessKey/secretKey为必填项）！");
        }
        return cloudStorageSetting;
    }
    /**
     * 获取公共访问的下载URL（无需签名，直接访问）
     * @param objectKey 完整对象键（如 "img-upload-dir/xxx.jpg"）
     * @return 公共访问URL
     */
    public static String getPublicDownloadUrl(String objectKey) {
        try {
            CloudStorageSetting setting = getCloudStorageSetting();
            String endpoint = setting.getEndpoint();
            String bucket = getBucket();

            // 确保endpoint以协议开头
            if (!endpoint.startsWith(HTTP_PREFIX) && !endpoint.startsWith(HTTPS_PREFIX)) {
                endpoint = HTTP_PREFIX + endpoint;
            }

            // 构建公共访问URL（格式：endpoint/bucket/objectKey）
            return String.format("%s/%s/%s",
                    StringUtils.removeEnd(endpoint, "/"),
                    bucket,
                    objectKey
            );
        } catch (Exception e) {
            log.error("生成MinIO公共下载URL失败", e);
            throw new ServiceException("生成下载链接失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除文件
     */
    public static void deleteFiles(String... objectKeys) {
        try {
            CloudStorageSetting setting = getCloudStorageSetting();
            MinioClient client = getMinioClient();
            String bucket = getBucket();

            // 构造批量删除请求
            List<DeleteObject> deleteObjects = new ArrayList<>();
            Arrays.stream(objectKeys).forEach(key -> deleteObjects.add(new DeleteObject(key)));

            // 执行批量删除
            Iterable<Result<DeleteError>> results = client.removeObjects(
                    RemoveObjectsArgs.builder()
                            .bucket(bucket)
                            .objects(deleteObjects)
                            .build()
            );

            // 处理删除结果
            for (Result<DeleteError> result : results) {
                DeleteError error = result.get();
                log.error("MinIO文件删除失败：{}，error: {}", error.objectName(), error.message());
            }
        } catch (Exception e) {
            log.error("MinIO批量删除文件失败", e);
            throw new ServiceException("MinIO文件删除失败：" + e.getMessage());
        }
    }


    /**
     * 生成唯一文件名
     */
    public static String generateUniqueKey(String fileName) {
        String suffix = StringUtils.isEmpty(fileName) ? ""
                : fileName.substring(fileName.lastIndexOf("."));
        return System.currentTimeMillis() + "_" + java.util.UUID.randomUUID().toString().replace("-", "") + suffix;
    }


    /**
     * 获取存储桶名称
     */
    public static String getBucket() {
        return getCloudStorageSetting().getBucket();
    }


    /**
     * 存储桶信息封装类（类似七牛的BucketInfo）
     */
    public static class BucketInfo {
        private final String bucketName;
        private final String region;

        public BucketInfo(String bucketName, String region) {
            this.bucketName = bucketName;
            this.region = region;
        }

        // getter方法
        public String getBucketName() {
            return bucketName;
        }

        public String getRegion() {
            return region;
        }
    }
}