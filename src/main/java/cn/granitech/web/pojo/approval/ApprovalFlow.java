package cn.granitech.web.pojo.approval;

import cn.granitech.variantorm.metadata.ID;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 审批-流程定义对象 t_approval_flow
 *
 * @author Kan XiangGui
 * @date 2023-06-28
 * @Description
 */
public class ApprovalFlow {
    /**
     * 流程定义id
     */
    private ID approvalFlowId;

    /**
     * 审批流程id
     */
    private ID approvalConfigId;

    /**
     * 流程定义json
     */
    private String flowDefinition;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdOn;

    /**
     * 创建人
     */
    private ID createdBy;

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

    public void setFlowDefinition(String flowDefinition) {
        this.flowDefinition = flowDefinition;
    }

    public String getFlowDefinition() {
        return flowDefinition;
    }

    public void setCreatedOn(Date createdOn) {
        this.createdOn = createdOn;
    }

    public Date getCreatedOn() {
        return createdOn;
    }

    public void setCreatedBy(ID createdBy) {
        this.createdBy = createdBy;
    }

    public ID getCreatedBy() {
        return createdBy;
    }

}
