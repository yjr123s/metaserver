package cn.granitech.integration.wxwork;

import java.util.List;

/**
 * 企业微信用户对象
 * @Author KanXiangGui
 * @Date 2024/04/30
 * @Description
 */
public class User {

    private String userid; // 成员UserID。对应管理端的账号
    private String name; // 成员名称
    private List<Long> department; // 成员所属部门id列表
    private List<Long> order; // 部门内的排序值
    private String position; // 职务信息
    private String mobile; // 手机号码
    private String gender; // 性别
    private String email; // 邮箱
    private String biz_mail; // 企业邮箱
    private List<Long> is_leader_in_dept; // 在所在的部门内是否为部门负责人
    private List<String> direct_leader; // 直属上级UserID
    private String avatar; // 头像url
    private String telephone; // 座机
    private String alias; // 别名
    private int status; // 激活状态
    private String address; // 地址
    private String english_name; // 英文名
    private String open_userid; // 全局唯一ID
    private int main_department; // 主部门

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



    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBiz_mail() {
        return biz_mail;
    }

    public void setBiz_mail(String biz_mail) {
        this.biz_mail = biz_mail;
    }

    public List<Long> getDepartment() {
        return department;
    }

    public void setDepartment(List<Long> department) {
        this.department = department;
    }

    public List<Long> getOrder() {
        return order;
    }

    public void setOrder(List<Long> order) {
        this.order = order;
    }

    public List<Long> getIs_leader_in_dept() {
        return is_leader_in_dept;
    }

    public void setIs_leader_in_dept(List<Long> is_leader_in_dept) {
        this.is_leader_in_dept = is_leader_in_dept;
    }

    public List<String> getDirect_leader() {
        return direct_leader;
    }

    public void setDirect_leader(List<String> direct_leader) {
        this.direct_leader = direct_leader;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEnglish_name() {
        return english_name;
    }

    public void setEnglish_name(String english_name) {
        this.english_name = english_name;
    }

    public String getOpen_userid() {
        return open_userid;
    }

    public void setOpen_userid(String open_userid) {
        this.open_userid = open_userid;
    }

    public int getMain_department() {
        return main_department;
    }

    public void setMain_department(int main_department) {
        this.main_department = main_department;
    }

    @Override
    public String toString() {
        return "User{" +
                "userid='" + userid + '\'' +
                ", name='" + name + '\'' +
                ", department=" + department +
                ", order=" + order +
                ", position='" + position + '\'' +
                ", mobile='" + mobile + '\'' +
                ", gender='" + gender + '\'' +
                ", email='" + email + '\'' +
                ", biz_mail='" + biz_mail + '\'' +
                ", is_leader_in_dept=" + is_leader_in_dept +
                ", direct_leader=" + direct_leader +
                ", avatar='" + avatar + '\'' +
                ", telephone='" + telephone + '\'' +
                ", alias='" + alias + '\'' +
                ", status=" + status +
                ", address='" + address + '\'' +
                ", english_name='" + english_name + '\'' +
                ", open_userid='" + open_userid + '\'' +
                ", main_department=" + main_department +
                '}';
    }
}
