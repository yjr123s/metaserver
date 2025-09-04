package cn.granitech.web.pojo.approval;

import cn.granitech.variantorm.metadata.ID;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 审批流程总对象
 *
 * @author Kan XiangGui
 * @date 2023-06-28
 * @Description
 */
public class ApprovalConfig {
    /**
     * 流程配置id
     */
    private ID approvalConfigId;

    /**
     * 最新的流程定义id
     */
    private ID approvalFlowId;

    /**
     * 实体code
     */
    private Integer entityCode;

    /**
     * 流程名称
     */
    private String flowName;

    /**
     * 是否禁用
     */
    private Boolean isDisabled;

    /**
     * 创建人
     */
    private ID createdBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdOn;

    /**
     * 修改用户
     */
    private ID modifiedBy;

    /**
     * 最近修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date modifiedOn;

    /**
     * 运行中的流程统计
     */
    private Integer runningTotal;
    /**
     * 结束的流程统计
     */
    private Integer completeTotal;
    /**
     * 流程类型 1-简易工作流 2-复杂工作流
     */
    private Integer flowType;

    public void setApprovalConfigId(ID approvalConfigId) {
        this.approvalConfigId = approvalConfigId;
    }

    public ID getApprovalConfigId() {
        return approvalConfigId;
    }

    public void setApprovalFlowId(ID approvalFlowId) {
        this.approvalFlowId = approvalFlowId;
    }

    public ID getApprovalFlowId() {
        return approvalFlowId;
    }

    public void setEntityCode(Integer entityCode) {
        this.entityCode = entityCode;
    }

    public Integer getEntityCode() {
        return entityCode;
    }

    public void setFlowName(String flowName) {
        this.flowName = flowName;
    }

    public String getFlowName() {
        return flowName;
    }

    public Boolean getIsDisabled() {
        return isDisabled;
    }

    public void setIsDisabled(Boolean isDisabled) {
        this.isDisabled = isDisabled;
    }

    public void setCreatedBy(ID createdBy) {
        this.createdBy = createdBy;
    }

    public ID getCreatedBy() {
        return createdBy;
    }

    public void setCreatedOn(Date createdOn) {
        this.createdOn = createdOn;
    }

    public Date getCreatedOn() {
        return createdOn;
    }

    public ID getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(ID modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public Date getModifiedOn() {
        return modifiedOn;
    }

    public void setModifiedOn(Date modifiedOn) {
        this.modifiedOn = modifiedOn;
    }

    public Integer getRunningTotal() {
        return runningTotal;
    }

    public void setRunningTotal(Integer runningTotal) {
        this.runningTotal = runningTotal;
    }

    public Integer getCompleteTotal() {
        return completeTotal;
    }

    public void setCompleteTotal(Integer completeTotal) {
        this.completeTotal = completeTotal;
    }

    public Integer getFlowType() {
        return flowType;
    }

    public void setFlowType(Integer flowType) {
        this.flowType = flowType;
    }
}
