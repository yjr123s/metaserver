package cn.granitech.web.pojo.application;


/**
 * @Author lg
 * @Date 2023/8/17 10:04
 * @Description:  短信配置
 */
public class SMSSetting {

    private boolean openStatus;

    private String appId;

    private String appKey;

    private String signature;

    public boolean getOpenStatus() {
        return openStatus;
    }

    public void setOpenStatus(boolean openStatus) {
        this.openStatus = openStatus;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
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


}
