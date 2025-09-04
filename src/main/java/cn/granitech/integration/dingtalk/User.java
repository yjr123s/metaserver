package cn.granitech.integration.dingtalk;

import java.util.List;

/**
 * 钉钉用户对象
 * @Author KanXiangGui
 * @Date 2023/11/24
 * @Description
 */
public class User {
    /**
     * 用户的userId
     */
    private String userid;
    /**
     * 用户姓名
     */
    private String name;
    /**
     * 扩展属性
     */
    private String extension;
    /**
     * 是否为企业的老板
     */
    private boolean boss;
    /**
     * 用户在当前开发者企业帐号范围内的唯一标识
     */
    private String unionid;
    /**
     * 是否企业帐号
     */
    private boolean exclusive_account;
    /**
     * 国际电话区号
     */
    private String mobile;
    /**
     * 是否激活了钉钉
     */
    private boolean active;
    /**
     * 是否为企业的管理员
     */
    private boolean admin;
    /**
     * 是否是部门的主管
     */
    private boolean leader;
    /**
     * 头像地址
     */
    private String avatar;
    /**
     * 是否号码隐藏
     */
    private boolean hide_mobile;

    /**
     * 所属部门id列表
     */
    private List<Long> dept_id_list;
    /**
     * 员工在部门中的排序
     */
    private long dept_order;
    /**
     * 国际电话区号
     */
    private String state_code;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 职位
     */
    private String title;


    public long getDept_order() {
        return dept_order;
    }

    public void setDept_order(long dept_order) {
        this.dept_order = dept_order;
    }

    public boolean isLeader() {
        return leader;
    }

    public void setLeader(boolean leader) {
        this.leader = leader;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public boolean isBoss() {
        return boss;
    }

    public void setBoss(boolean boss) {
        this.boss = boss;
    }

    public String getUnionid() {
        return unionid;
    }

    public void setUnionid(String unionid) {
        this.unionid = unionid;
    }

    public boolean isExclusive_account() {
        return exclusive_account;
    }

    public void setExclusive_account(boolean exclusive_account) {
        this.exclusive_account = exclusive_account;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public boolean isHide_mobile() {
        return hide_mobile;
    }

    public void setHide_mobile(boolean hide_mobile) {
        this.hide_mobile = hide_mobile;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Long> getDept_id_list() {
        return dept_id_list;
    }

    public void setDept_id_list(List<Long> dept_id_list) {
        this.dept_id_list = dept_id_list;
    }

    public String getState_code() {
        return state_code;
    }

    public void setState_code(String state_code) {
        this.state_code = state_code;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return "User{" +
                "userid='" + userid + '\'' +
                ", name='" + name + '\'' +
                ", extension='" + extension + '\'' +
                ", boss=" + boss +
                ", unionid='" + unionid + '\'' +
                ", exclusive_account=" + exclusive_account +
                ", mobile='" + mobile + '\'' +
                ", active=" + active +
                ", admin=" + admin +
                ", leader=" + leader +
                ", avatar='" + avatar + '\'' +
                ", hide_mobile=" + hide_mobile +
                ", dept_id_list=" + dept_id_list +
                ", dept_order=" + dept_order +
                ", state_code='" + state_code + '\'' +
                ", email='" + email + '\'' +
                ", title='" + title + '\'' +
                '}';
    }
}
