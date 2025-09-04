package cn.granitech.web.pojo;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/26 17:14
 * @Version: 1.0
 */

public class LoginInfo {

    private String user;
    private String password;
    private String imgCode;


    /**
     * 是否自动登录
     * 目前只有小程序使用
     */
    private boolean autoLogin;

    public String getImgCode() {
        return imgCode;
    }

    public void setImgCode(String imgCode) {
        this.imgCode = imgCode;
    }

    public boolean getAutoLogin() {
        return autoLogin;
    }

    public void setAutoLogin(boolean autoLogin) {
        this.autoLogin = autoLogin;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
