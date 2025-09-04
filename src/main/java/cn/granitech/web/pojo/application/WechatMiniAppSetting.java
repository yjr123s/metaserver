package cn.granitech.web.pojo.application;


/**
 * @Author lg
 * @Date 2023/8/17 10:06
 * @Description: 小程序配置
 */
public class WechatMiniAppSetting {

    private boolean openStatus;
    /**
     * APPID
     */
    private String appId;
    /**
     * AppSecret
     */
    private String appSecret;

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

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }
}
