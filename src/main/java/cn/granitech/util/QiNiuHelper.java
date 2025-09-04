package cn.granitech.util;

import cn.granitech.exception.ServiceException;
import cn.granitech.web.pojo.application.CloudStorageSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSON;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.DownloadUrl;
import com.qiniu.storage.Region;
import com.qiniu.storage.model.BatchStatus;
import com.qiniu.storage.model.BucketInfo;
import com.qiniu.util.Auth;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

/**
 * @Author lg
 * @Date 2023/11/23 10:34
 * @Description: 七牛云工具类
 */
public class QiNiuHelper {

    private final static Logger log = LoggerFactory.getLogger(QiNiuHelper.class);

    private static SystemSetting systemSetting = null;

    private static Configuration cfg = new Configuration(Region.autoRegion());

    private static String HTTP = "http://";
    private static String HTTPS = "https://";

    /**
     * 获取token
     *
     * @param fileKey 为空则是获取 简单上传token，不为空则是 覆盖上传token
     * @return
     */
    public static String getToken(String fileKey) {
        Auth auth = getAuth();
        String bucket = getBucket();
        String upToken = StringUtils.isBlank(fileKey) ? auth.uploadToken(bucket) : auth.uploadToken(bucket, fileKey);
        return upToken;
    }

    public static BucketInfo getBucketInfo() throws QiniuException {
        Auth auth = getAuth();
        String bucket = getBucket();
        BucketManager bucketManager = new BucketManager(auth, cfg);
        return bucketManager.getBucketInfo(bucket);
    }


    /**
     * 批量删除文件
     *
     * @param keyList
     * @throws QiniuException
     */
    public static void deleteFiles(String... keyList) throws QiniuException {
        Auth auth = getAuth();
        String bucket = getBucket();
        BucketManager bucketManager = new BucketManager(auth, cfg);
        try {
            //单次批量请求的文件数量不得超过1000
            BucketManager.BatchOperations batchOperations = new BucketManager.BatchOperations();
            batchOperations.addDeleteOp(bucket, keyList);
            Response response = bucketManager.batch(batchOperations);
            BatchStatus[] batchStatusList = response.jsonToObject(BatchStatus[].class);
            for (int i = 0; i < keyList.length; i++) {
                BatchStatus status = batchStatusList[i];
                String key = keyList[i];
                if (status.code == 200) {
                    log.info("七牛云文件删除：{}", key);
                } else {
                    log.info("七牛云文件删除失败：{}，error:", key, status.data.error);
                }
            }
        } catch (QiniuException ex) {
            log.error("七牛云文件删除失败", ex);
            throw ex;
        }
    }

    /**
     * 获取下载链接
     *
     * @param key 文件key
     * @return
     * @throws QiniuException
     */
    public static String getDownloadUrl(String key,boolean useHttps) throws QiniuException {
        Auth auth = getAuth();
        CloudStorageSetting cloudStorage = getCloudStorageSetting();
        String host = cloudStorage.getHost();
        if(host.startsWith(HTTP)){
            host = host.substring(HTTP.length());
            useHttps = false;
        }else if(host.startsWith(HTTPS)){
            host = host.substring(HTTPS.length());
            useHttps = true;
        }
        DownloadUrl url = new DownloadUrl(host, useHttps, key);
        // 带有效期
        long expireInSeconds = 3600;//1小时，可以自定义链接过期时间
        long deadline = System.currentTimeMillis() / 1000 + expireInSeconds;
        String urlString = url.buildURL(auth, deadline);
        return urlString;
    }


    private static CloudStorageSetting getCloudStorageSetting() {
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
        if (StringUtils.isBlank(cloudStorageSetting.getAccessKey()) || StringUtils.isBlank(cloudStorageSetting.getSecretKey()) ||
                StringUtils.isBlank(cloudStorageSetting.getBucket()) || StringUtils.isBlank(cloudStorageSetting.getHost())) {
            throw new ServiceException("云存储配置信息异常！");
        }
        return cloudStorageSetting;
    }

    private static Auth getAuth() {
        CloudStorageSetting cloudStorageSetting = getCloudStorageSetting();
        String accessKey = cloudStorageSetting.getAccessKey();
        String secretKey = cloudStorageSetting.getSecretKey();
        return Auth.create(accessKey, secretKey);
    }

    private static String getBucket() {
        String bucket = getCloudStorageSetting().getBucket();
        return bucket;
    }

}
