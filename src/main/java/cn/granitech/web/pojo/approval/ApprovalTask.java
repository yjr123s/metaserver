package cn.granitech.web.pojo.approval;

import cn.granitech.variantorm.metadata.ID;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 审批-任务对象 t_approval_task
 *
 * @author Kan XiangGui
 * @date 2023-06-28
 * @Description
 */
public class ApprovalTask {
    /**
     * 流程任务id
     */
    private ID approvalTaskId;

    /**
     * 流程定义id
     */
    private ID approvalFlowId;

    /**
     * 流程配置ID
     */
    private ID approvalConfigId;

    /**
     * 关联实体ID
     */
    private ID entityId;
    /**
     * 当前节点
     */
    private Integer currentNode;

    /**
     * 1:会签 2:或签
     */
    private Integer signType;

    /**
     * 步骤名称
     */
    private String stepName;
    /**
     * 最近批注
     */
    private String remark;
    /**
     * 最近审批人
     */
    private ID approvalUser;

    /**
     * 审批人
     */
    private ID[] approver;

    /**
     * 抄送人
     */
    private ID[] ccTo;

    /**
     * 最近审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalOn;

    /**
     * 扩展属性 (JSON Map)
     */
    private String attrMore;

    /**
     * 审核状态
     */
    private Integer approvalStatus;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdOn;

    /**
     * 创建人
     */
    private ID createdBy;
    /**
     * 复杂工作流实例ID
     */
    private String wfProcInsId;
    /**
     * 复杂工作流任务ID
     */
    private String wfTaskId;

    public Date getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(Date createdOn) {
        this.createdOn = createdOn;
    }

    public ID getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(ID createdBy) {
        this.createdBy = createdBy;
    }

    public void setApprovalTaskId(ID approvalTaskId) {
        this.approvalTaskId = approvalTaskId;
    }

    public ID getApprovalTaskId() {
        return approvalTaskId;
    }

    public void setApprovalFlowId(ID approvalFlowId) {
        this.approvalFlowId = approvalFlowId;
    }

    public ID getApprovalFlowId() {
        return approvalFlowId;
    }

    public ID getApprovalConfigId() {
        return approvalConfigId;
    }

    public void setApprovalConfigId(ID approvalConfigId) {
        this.approvalConfigId = approvalConfigId;
    }

    public ID getApprovalUser() {
        return approvalUser;
    }

    public void setApprovalUser(ID approvalUser) {
        this.approvalUser = approvalUser;
    }

    public ID getEntityId() {
        return entityId;
    }

    public void setEntityId(ID entityId) {
        this.entityId = entityId;
    }

    public Integer getCurrentNode() {
        return currentNode;
    }

    public Integer getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(Integer approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public void setCurrentNode(Integer currentNode) {
        this.currentNode = currentNode;
    }

    public Integer getSignType() {
        return signType;
    }

    public void setSignType(Integer signType) {
        this.signType = signType;
    }

    public void setStepName(String stepName) {
        this.stepName = stepName;
    }

    public String getStepName() {
        return stepName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public void setApprover(ID[] approver) {
        this.approver = approver;
    }

    public ID[] getApprover() {
        return approver;
    }

    public ID[] getCcTo() {
        return ccTo;
    }

    public void setCcTo(ID[] ccTo) {
        this.ccTo = ccTo;
    }

    public Date getApprovalOn() {
        return approvalOn;
    }

    public void setApprovalOn(Date approvalOn) {
        this.approvalOn = approvalOn;
    }

    public void setAttrMore(String attrMore) {
        this.attrMore = attrMore;
    }

    public String getAttrMore() {
        return attrMore;
    }

    public String getWfProcInsId() {
        return wfProcInsId;
    }

    public void setWfProcInsId(String wfProcInsId) {
        this.wfProcInsId = wfProcInsId;
    }

    public String getWfTaskId() {
        return wfTaskId;
    }

    public void setWfTaskId(String wfTaskId) {
        this.wfTaskId = wfTaskId;
    }
}
