package cn.granitech.web.pojo;


/**
 * 注册授权对象
 *
 * @Author KanXiangGui
 * @Date 2023/11/10
 * @Description
 */
public class RegisterLicense {
    /**
     * 账号
     */
    private String account;
    /**
     * 秘钥
     */
    private String secretKey;
    /**
     * 授权码
     */
    private String licenseCode;
    /**
     * 离线授权码
     */
    private String offlineSign;

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getLicenseCode() {
        return licenseCode;
    }

    public void setLicenseCode(String licenseCode) {
        this.licenseCode = licenseCode;
    }

    public String getOfflineSign() {
        return offlineSign;
    }

    public void setOfflineSign(String offlineSign) {
        this.offlineSign = offlineSign;
    }
}
