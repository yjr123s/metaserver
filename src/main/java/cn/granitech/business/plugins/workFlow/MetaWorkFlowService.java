package cn.granitech.business.plugins.workFlow;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.approval.ApprovalTask;
import cn.granitech.web.pojo.approval.node.TaskChildNode;
import cn.granitech.web.pojo.approval.vo.ApprovalStepsVO;
import cn.granitech.web.pojo.approval.vo.HisActivityInsVO;

import java.util.List;
import java.util.Map;

/**
 * @Author KanXiangGui
 * @Date 2024/1/25
 */
public interface MetaWorkFlowService {

    /**
     * 发送信号消息
     * @param approvalTaskId
     * @param messageName
     */
    void sendSignal(ID approvalTaskId, String messageName);

    /**
     * 用户task审批节点
     *
     * @param approvalTaskId
     * @return
     */
    Object getUserTask(ID approvalTaskId);

    /**
     * 获取审批节点集合
     *
     * @return
     */
    List<ApprovalStepsVO> getApprovalStepsVOList(String wfProcInsIdId, ApprovalTask approvalTask);


    /**
     * 获取流程变量
     */
    Map<String, Object> getProcessVariables(String processInstanceId);

    List<HisActivityInsVO> getHistoricActivityInstancesList(String wfProcInsIdId);

    void updateApprovalUser(String wfTaskId,List<ID> newUserList,List<ID> deleteUserList);
}
