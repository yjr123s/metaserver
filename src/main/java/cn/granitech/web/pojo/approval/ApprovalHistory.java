package cn.granitech.web.pojo.approval;

import cn.granitech.variantorm.metadata.ID;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 审批-历史对象 t_approval_history
 *
 * @author Kan XiangGui
 * @date 2023-06-28
 * @Description
 */
public class ApprovalHistory {

    /**
     * 流程任务id
     */
    private ID approvalTaskId;

    /**
     * 流程定义id
     */
    private ID approvalFlowId;

    /**
     * 审批人
     */
    private ID approver;

    /**
     * 步骤名称
     */
    private String stepName;
    /**
     * 节点类型
     */
    private Integer nodeType;

    /**
     * 当前步骤节点
     */
    private Integer currentNode;
    /**
     * 当前步骤抄送人
     */
    private ID[] currentCCTo;

    /**
     * 是否驳回
     */
    private Boolean isBacked;

    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalOn;

    /**
     * 批注
     */
    private String remark;
    /**
     * 签名图片
     */
    private String signatureImage;

    public String getSignatureImage() {
        return signatureImage;
    }

    public void setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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

    public ID[] getCurrentCCTo() {
        return currentCCTo;
    }

    public void setCurrentCCTo(ID[] currentCCTo) {
        this.currentCCTo = currentCCTo;
    }

    public void setApprover(ID approver) {
        this.approver = approver;
    }

    public ID getApprover() {
        return approver;
    }

    public Boolean getIsBacked() {
        return isBacked;
    }

    public void setIsBacked(Boolean backed) {
        this.isBacked = backed;
    }

    public void setApprovalOn(Date approvalOn) {
        this.approvalOn = approvalOn;
    }

    public Date getApprovalOn() {
        return approvalOn;
    }

    public Integer getNodeType() {
        return nodeType;
    }

    public void setNodeType(Integer nodeType) {
        this.nodeType = nodeType;
    }
}
