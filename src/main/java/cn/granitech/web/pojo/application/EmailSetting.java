package cn.granitech.web.pojo.application;


/**
 * @Author lg
 * @Date 2023/8/17 10:06
 * @Description:  邮件配置
 */
public class EmailSetting {

    private boolean openStatus;

    /**
     * 发送类型
     * 0: SUBMAIL
     * 1. SMTP
     */
    private int sendType;

    /*********************** SUBMAIL参数 ⬇  *************************/
    /**
     *APPID
     */
    private String appId;
    /**
     *APPKEY
     */
    private String appKey;
    /**
     *发件人地址
     */
    private String from;
    /**
     *发件人名称
     */
    private String fromName;
    /**
     *抄送地址
     */
    private String cc;

    /*********************** SMTP参数 ⬇  *************************/

    private String smtpHost;
    private Integer smtpPort;
    private Boolean smtpUseSSL;
    private Boolean smtpUseSTARTTLS;
    private String smtpUsername;
    private String smtpPassword;


    public int getSendType() {
        return sendType;
    }

    public void setSendType(int sendType) {
        this.sendType = sendType;
    }

    public String getSmtpHost() {
        return smtpHost;
    }

    public void setSmtpHost(String smtpHost) {
        this.smtpHost = smtpHost;
    }

    public Integer getSmtpPort() {
        return smtpPort;
    }

    public void setSmtpPort(Integer smtpPort) {
        this.smtpPort = smtpPort;
    }

    public Boolean getSmtpUseSSL() {
        return smtpUseSSL;
    }

    public void setSmtpUseSSL(Boolean smtpUseSSL) {
        this.smtpUseSSL = smtpUseSSL;
    }

    public Boolean getSmtpUseSTARTTLS() {
        return smtpUseSTARTTLS;
    }

    public void setSmtpUseSTARTTLS(Boolean smtpUseSTARTTLS) {
        this.smtpUseSTARTTLS = smtpUseSTARTTLS;
    }

    public String getSmtpUsername() {
        return smtpUsername;
    }

    public void setSmtpUsername(String smtpUsername) {
        this.smtpUsername = smtpUsername;
    }

    public String getSmtpPassword() {
        return smtpPassword;
    }

    public void setSmtpPassword(String smtpPassword) {
        this.smtpPassword = smtpPassword;
    }

    public boolean getOpenStatus() {
        return openStatus;
    }

    public void setOpenStatus(boolean openStatus) {
        this.openStatus = openStatus;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppKey() {
        return appKey;
    }

    public void setAppKey(String appKey) {
        this.appKey = appKey;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getFromName() {
        return fromName;
    }

    public void setFromName(String fromName) {
        this.fromName = fromName;
    }

    public String getCc() {
        return cc;
    }

    public void setCc(String cc) {
        this.cc = cc;
    }
}
