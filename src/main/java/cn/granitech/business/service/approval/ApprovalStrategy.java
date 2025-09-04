package cn.granitech.business.service.approval;

import cn.granitech.web.pojo.approval.ApprovalTask;
import cn.granitech.web.pojo.approval.dto.ApprovalProcessDTO;
import cn.granitech.web.pojo.approval.node.TaskChildNode;

/**
 * 流程策略模式
 * @author Kan XiangGui
 * @date 2023-07-12
 * @Description
 */
public interface ApprovalStrategy {

    void execute( ApprovalTask approvalTask, TaskChildNode taskChildNode, ApprovalProcessDTO approvalProcessDTO);
}
