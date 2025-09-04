package cn.granitech.web.pojo.approval.vo;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.approval.ApprovalTask;

import java.util.List;
import java.util.Map;

/**
 * @Author KanXiangGui
 * @Date 2023/10/12
 * @Description
 */
public class RecordApprovalState {
    /**
     * 审核状态
     */
    private Integer approvalStatus;
    /**
     * 审核状态
     */
    private ID recordId;
    /**
     * 审核任务ID
     */
    private ID approvalTaskId;
    /**
     * 是否能审批
     */
    private boolean imApproval;
    /**
     * 是否能提交审核
     */
    private boolean startApproval;

    /**
     * 是否能查看审批历史
     */
    private boolean queryHistory;

    /**
     * 是否能修改记录
     */
    private boolean updateRecord;

    /**
     * 是否能撤销审批
     */
    private boolean revokeApproval;

    /**
     * 是否能撤回审批
     */
    private boolean withdrawApproval;

    /**
     * 并行任务
     */
    private List<ApprovalTask> parallelTasks;

    /**
     * 流程变量
     */
    private Map<String, Object> flowVariables;

    public boolean isWithdrawApproval() {
        return withdrawApproval;
    }

    public void setWithdrawApproval(boolean withdrawApproval) {
        this.withdrawApproval = withdrawApproval;
    }

    public boolean isUpdateRecord() {
        return updateRecord;
    }

    public void setUpdateRecord(boolean updateRecord) {
        this.updateRecord = updateRecord;
    }

    public ID getRecordId() {
        return recordId;
    }

    public void setRecordId(ID recordId) {
        this.recordId = recordId;
    }

    public boolean isQueryHistory() {
        return queryHistory;
    }

    public void setQueryHistory(boolean queryHistory) {
        this.queryHistory = queryHistory;
    }

    public boolean isRevokeApproval() {
        return revokeApproval;
    }

    public void setRevokeApproval(boolean revokeApproval) {
        this.revokeApproval = revokeApproval;
    }

    public Integer getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(Integer approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public ID getApprovalTaskId() {
        return approvalTaskId;
    }

    public void setApprovalTaskId(ID approvalTaskId) {
        this.approvalTaskId = approvalTaskId;
    }

    public boolean isImApproval() {
        return imApproval;
    }

    public void setImApproval(boolean imApproval) {
        this.imApproval = imApproval;
    }

    public boolean isStartApproval() {
        return startApproval;
    }

    public void setStartApproval(boolean startApproval) {
        this.startApproval = startApproval;
    }

    public List<ApprovalTask> getParallelTasks() {
        return parallelTasks;
    }

    public void setParallelTasks(List<ApprovalTask> parallelTasks) {
        this.parallelTasks = parallelTasks;
    }

    public Map<String, Object> getFlowVariables() {
        return flowVariables;
    }

    public void setFlowVariables(Map<String, Object> flowVariables) {
        this.flowVariables = flowVariables;
    }
}

