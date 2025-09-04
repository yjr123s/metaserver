package cn.granitech.web.pojo.vo;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;
import java.util.List;

public class SelectAllDTO {
    // 单位ID
    private String unitId;
    private String planBatchId;
    private Integer police_type;
    // 导出类型列表
    private List<String> exportTypeList;
    private List<String> userList;


    // 初始开始日期
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date InitialStartDate;

    // 初始发布结束日期
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date InitiaReleaseEndDate;

    // 禁止退休日期
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date prohibitedRetirementDate;

    // 退休日期
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date entryDate;

    private int type;

    public Integer getPolice_type() {
        return police_type;
    }

    public void setPolice_type(Integer police_type) {
        this.police_type = police_type;
    }

    public String getPlanBatchId() {
        return planBatchId;
    }

    public void setPlanBatchId(String planBatchId) {
        this.planBatchId = planBatchId;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public List<String> getUserList() {
        return userList;
    }

    public void setUserList(List<String> userList) {
        this.userList = userList;
    }

    public String getUnitId() {
        return unitId;
    }

    public void setUnitId(String unitId) {
        this.unitId = unitId;
    }

    public List<String> getExportTypeList() {
        return exportTypeList;
    }

    public void setExportTypeList(List<String> exportTypeList) {
        this.exportTypeList = exportTypeList;
    }

    public Date getInitialStartDate() {
        return InitialStartDate;
    }

    public void setInitialStartDate(Date initialStartDate) {
        InitialStartDate = initialStartDate;
    }

    public Date getInitiaReleaseEndDate() {
        return InitiaReleaseEndDate;
    }

    public void setInitiaReleaseEndDate(Date initiaReleaseEndDate) {
        InitiaReleaseEndDate = initiaReleaseEndDate;
    }

    public Date getProhibitedRetirementDate() {
        return prohibitedRetirementDate;
    }

    public void setProhibitedRetirementDate(Date prohibitedRetirementDate) {
        this.prohibitedRetirementDate = prohibitedRetirementDate;
    }

    public Date getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(Date entryDate) {
        this.entryDate = entryDate;
    }
}
