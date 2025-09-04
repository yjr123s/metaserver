package cn.granitech.web.pojo.approval.dto;

import cn.granitech.web.pojo.approval.node.NodeRole;

import java.util.List;

/**
 * @author Kan XiangGui
 * @date 2023-07-07
 * @Description
 */
public class ApprovalProcessDTO {
    /**
     * 关联实体ID
     */
    private String entityId;
    /**
     * 批注
     */
    private String remark;
    /**
     * 是否驳回
     */
    private Boolean isBacked;
    /**
     * 签名图片Base64
     */
    private String signatureImage;
    /**
     * 下个审批人
     */
    private List<NodeRole> nextApprovalUserList;
    /**
     * 本次抄送人
     */
    private List<NodeRole> currentCCToUserList;

    public ApprovalProcessDTO() {
    }

    public ApprovalProcessDTO(String entityId, String remark, Boolean isBacked) {
        this.entityId = entityId;
        this.remark = remark;
        this.isBacked = isBacked;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Boolean getIsBacked() {
        return this.isBacked;
    }

    public void setIsBacked(Boolean isBacked) {
        this.isBacked = isBacked;
    }

    public String getSignatureImage() {
        return signatureImage;
    }

    public void setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
    }

    public List<NodeRole> getNextApprovalUserList() {
        return nextApprovalUserList;
    }

    public void setNextApprovalUserList(List<NodeRole> nextApprovalUserList) {
        this.nextApprovalUserList = nextApprovalUserList;
    }

    public List<NodeRole> getCurrentCCToUserList() {
        return currentCCToUserList;
    }

    public void setCurrentCCToUserList(List<NodeRole> currentCCToUserList) {
        this.currentCCToUserList = currentCCToUserList;
    }
}
