package cn.granitech.web.pojo;

public class CodeLoginInfo {

    private String mobilePhone;
    private String code;


    /**
     * 是否自动登录
     * 目前只有小程序使用
     */
    private boolean autoLogin;

    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean getAutoLogin() {
        return autoLogin;
    }

    public void setAutoLogin(boolean autoLogin) {
        this.autoLogin = autoLogin;
    }
}
