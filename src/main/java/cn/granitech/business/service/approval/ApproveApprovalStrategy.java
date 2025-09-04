package cn.granitech.business.service.approval;

import cn.granitech.business.service.ApprovalService;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.NotificationService;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.MessageEnum;
import cn.granitech.web.pojo.approval.ApprovalTask;
import cn.granitech.web.pojo.approval.dto.ApprovalProcessDTO;
import cn.granitech.web.pojo.approval.node.TaskChildNode;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 审核
 *
 * @author Kan XiangGui
 * @date 2023-07-12
 * @Description
 */
@Component
public class ApproveApprovalStrategy implements ApprovalStrategy {

    @Override
    public void execute(ApprovalTask approvalTask, TaskChildNode taskChildNode, ApprovalProcessDTO approvalProcessDTO) {
        CrudService crudService = SpringHelper.getBean(CrudService.class);
        ApprovalService approvalService = SpringHelper.getBean(ApprovalService.class);
        NotificationService notificationService = SpringHelper.getBean(NotificationService.class);
        EntityRecord entityRecord = crudService.queryById(approvalTask.getEntityId());


        //审核人
        List<ID> approverUserIds = approvalService.getApproverUserIdsByNodeType(taskChildNode.getNodeRoleType(), taskChildNode.getNodeRoleList(), entityRecord, taskChildNode.getDeptLevel());
        ID[] userIds = approverUserIds.toArray(new ID[approverUserIds.size()]);
        approvalTask.setApprover(userIds);

        approvalTask.setSignType(taskChildNode.getMultiPersonApproval());
        approvalTask.setStepName(taskChildNode.getNodeName());
        //消息通知
        notificationService.addApprovalNotification(userIds, approvalTask.getEntityId(), MessageEnum.APPROVAL_MSG_REVIEW);
    }
}
