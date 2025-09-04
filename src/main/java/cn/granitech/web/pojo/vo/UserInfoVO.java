package cn.granitech.web.pojo.vo;

import cn.granitech.variantorm.metadata.ID;

import java.util.List;

/**
 * 用户信息（部门页面渲染）
 *
 * @Author KanXiangGui
 * @Date 2023/10/11
 * @Description
 */
public class UserInfoVO {
    private ID userId;
    private String userName;
    private List<ID> teamIds;
    private List<ID> roleIds;
    private String departmentName;
    private String userAvatar;

    public ID getUserId() {
        return userId;
    }

    public void setUserId(ID userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public List<ID> getTeamIds() {
        return teamIds;
    }

    public void setTeamIds(List<ID> teamIds) {
        this.teamIds = teamIds;
    }

    public List<ID> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(List<ID> roleIds) {
        this.roleIds = roleIds;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }
}
