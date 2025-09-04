package cn.granitech.web.pojo.approval.vo;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.pojo.IDName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;
import java.util.List;

public class ApprovalStepsVO {
    /**
     * ID
     */
    private ID recordId;

    /**
     * approvalTaskID
     */
    private ID approvalTaskId;
    /**
     * 步骤人
     */
    private String stepUserName;
    /**
     * 步骤审批人
     */
    private List<IDName> stepUserList;
    /**
     * 审核状态
     */
    private Integer state;
    /**
     * 审核步骤
     */
    private String stepName;
    /**
     * 节点
     */
    private Integer currentNode;
    /**
     * 备注
     */
    private String remark;
    /**
     * 是否驳回
     */
    private Boolean isBacked;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdOn;
    /**
     * 操作类型（1：转审，2：加签）
     */
    private Integer operationState;
    /**
     * 1:会签 2:或签
     */
    private Integer signType;

    /**
     * 节点类型
     */
    private Integer nodeType;
    /**
     * 签名图片
     */
    private String signatureImage;

    /**
     * 子流程记录
     */
    private IDName subRecord;

    /**
     * 流程类型 1-简易工作流 2-复杂工作流
     */
    private int flowType;

    public ID getApprovalTaskId() {
        return approvalTaskId;
    }

    public void setApprovalTaskId(ID approvalTaskId) {
        this.approvalTaskId = approvalTaskId;
    }

    public List<IDName> getStepUserList() {
        return stepUserList;
    }

    public void setStepUserList(List<IDName> stepUserList) {
        this.stepUserList = stepUserList;
    }

    public IDName getSubRecord() {
        return subRecord;
    }

    public void setSubRecord(IDName subRecord) {
        this.subRecord = subRecord;
    }

    public ID getRecordId() {
        return recordId;
    }

    public void setRecordId(ID recordId) {
        this.recordId = recordId;
    }

    public String getStepUserName() {
        return stepUserName;
    }

    public void setStepUserName(String stepUserName) {
        this.stepUserName = stepUserName;
    }

    public String getStepName() {
        return stepName;
    }

    public void setStepName(String stepName) {
        this.stepName = stepName;
    }

    public Integer getCurrentNode() {
        return currentNode;
    }

    public void setCurrentNode(Integer currentNode) {
        this.currentNode = currentNode;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Boolean getIsBacked() {
        return isBacked;
    }

    public void setIsBacked(Boolean isBacked) {
        this.isBacked = isBacked;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public Date getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(Date createdOn) {
        this.createdOn = createdOn;
    }

    public Integer getOperationState() {
        return operationState;
    }

    public void setOperationState(Integer operationState) {
        this.operationState = operationState;
    }

    public Integer getSignType() {
        return signType;
    }

    public void setSignType(Integer signType) {
        this.signType = signType;
    }

    public Integer getNodeType() {
        return nodeType;
    }

    public void setNodeType(Integer nodeType) {
        this.nodeType = nodeType;
    }

    public String getSignatureImage() {
        return signatureImage;
    }

    public void setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
    }

    public int getFlowType() {
        return flowType;
    }

    public void setFlowType(int flowType) {
        this.flowType = flowType;
    }
}
