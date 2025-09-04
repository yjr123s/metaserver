package cn.granitech.web.pojo;

public class FormUploadParam {

    private String cloudStorage; // 是否开启云存储："true" or "false"

    private String cloudUploadToken;

    private String picUploadURL;

    private String fileUploadURL;

    private String picDownloadPrefix;

    private String fileDownloadPrefix;

    public String getCloudStorage() {
        return cloudStorage;
    }

    public void setCloudStorage(String cloudStorage) {
        this.cloudStorage = cloudStorage;
    }

    public String getCloudUploadToken() {
        return cloudUploadToken;
    }

    public void setCloudUploadToken(String cloudUploadToken) {
        this.cloudUploadToken = cloudUploadToken;
    }

    public String getPicUploadURL() {
        return picUploadURL;
    }

    public void setPicUploadURL(String picUploadURL) {
        this.picUploadURL = picUploadURL;
    }

    public String getFileUploadURL() {
        return fileUploadURL;
    }

    public void setFileUploadURL(String fileUploadURL) {
        this.fileUploadURL = fileUploadURL;
    }

    public String getPicDownloadPrefix() {
        return picDownloadPrefix;
    }

    public void setPicDownloadPrefix(String picDownloadPrefix) {
        this.picDownloadPrefix = picDownloadPrefix;
    }

    public String getFileDownloadPrefix() {
        return fileDownloadPrefix;
    }

    public void setFileDownloadPrefix(String fileDownloadPrefix) {
        this.fileDownloadPrefix = fileDownloadPrefix;
    }
}
