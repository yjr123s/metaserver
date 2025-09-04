package cn.granitech.web.pojo.application;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @Author lg
 * @Date 2023/8/17 10:06
 * @Description:  云存储配置
 */
@Component
//@Configuration
public class CloudStorageSetting {

    @Value("${systemSetting.cloudStorageSetting.openStatus}")
    private boolean openStatus;

    @Value("${systemSetting.cloudStorageSetting.accessKey}")
    private String accessKey;

    @Value("${systemSetting.cloudStorageSetting.secretKey}")
    private String secretKey;

    @Value("${systemSetting.cloudStorageSetting.bucket}")
    private String bucket;

    @Value("${systemSetting.cloudStorageSetting.host}")
    private String host;

    @Value("${systemSetting.cloudStorageSetting.endpoint}")
    private String endpoint;

    public boolean isOpenStatus() {
        return openStatus;
    }

    public void setOpenStatus(boolean openStatus) {
        this.openStatus = openStatus;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }
}
