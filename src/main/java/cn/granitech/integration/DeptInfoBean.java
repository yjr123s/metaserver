package cn.granitech.integration;

import java.util.List;

/**
 * @Author KanXiangGui
 * @Date 2023/11/29
 * @Description
 */
public class DeptInfoBean {

    private String departmentName;
    private String parentDepartmentId;
    private String description;
    private String externalDepartmentId;

    private List<String> leaderIdList;

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getParentDepartmentId() {
        return parentDepartmentId;
    }

    public void setParentDepartmentId(String parentDepartmentId) {
        this.parentDepartmentId = parentDepartmentId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }

    public void setExternalDepartmentId(String externalDepartmentId) {
        this.externalDepartmentId = externalDepartmentId;
    }

    public List<String> getLeaderIdList() {
        return leaderIdList;
    }

    public void setLeaderIdList(List<String> leaderIdList) {
        this.leaderIdList = leaderIdList;
    }
}
