package cn.granitech.integration.dingtalk;

/**
 * 钉钉用户个人用户信息
 *
 * @Author KanXiangGui
 * @Date 2023/11/24
 * @Description
 */
public class UserLoginInfo {
    /**
     * 用户的钉钉昵称
     */
    private String nick;
    /**
     * 用户的unionId
     */
    private String unionId;
    /**
     * 用户的openId
     */
    private String openId;
    /**
     * 用户的手机号
     */
    private String mobile;
    /**
     * 手机号对应的国家号
     */
    private String stateCode;

    public String getNick() {
        return nick;
    }

    public void setNick(String nick) {
        this.nick = nick;
    }

    public String getUnionId() {
        return unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getStateCode() {
        return stateCode;
    }

    public void setStateCode(String stateCode) {
        this.stateCode = stateCode;
    }

    @Override
    public String toString() {
        return "UserInfo{" + "nick='" + nick + '\'' + ", unionId='" + unionId + '\'' + ", openId='" + openId + '\'' + ", mobile='" + mobile + '\'' + ", stateCode='" + stateCode + '\'' + '}';
    }
}
