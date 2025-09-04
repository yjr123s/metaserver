package cn.granitech.web.enumration;

/**
 * 上传类型枚举
 */
public enum UploadTypeEnum {

    FILE("/file/get"),

    Picture("/picture/get");

    String urlPrefix;

    UploadTypeEnum(String urlPrefix) {
        this.urlPrefix = urlPrefix;
    }

    public String getUrlPrefix() {
        return urlPrefix;
    }

    public void setUrlPrefix(String urlPrefix) {
        this.urlPrefix = urlPrefix;
    }
}
