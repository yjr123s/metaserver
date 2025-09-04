package cn.granitech.business.service.approval;

import cn.granitech.business.service.ApprovalService;
import cn.granitech.business.service.NotificationService;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.constant.ApprovalConstant;
import cn.granitech.web.enumration.MessageEnum;
import cn.granitech.web.enumration.NotificationTypeEnum;
import cn.granitech.web.pojo.approval.ApprovalTask;
import cn.granitech.web.pojo.approval.dto.ApprovalProcessDTO;
import cn.granitech.web.pojo.approval.node.TaskChildNode;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * 抄送
 *
 * @author Kan XiangGui
 * @date 2023-07-12
 * @Description
 */
@Component
public class SendApprovalStrategy implements ApprovalStrategy {

    @Override
    public void execute(ApprovalTask approvalTask, TaskChildNode taskChildNode, ApprovalProcessDTO approvalProcessDTO) {
        ApprovalService approvalService = SpringHelper.getBean(ApprovalService.class);
        NotificationService notificationService = SpringHelper.getBean(NotificationService.class);
        //原抄送对象
        ID[] ccTo = approvalTask.getCcTo();
        //当前抄送对象
        List<ID> ccUserIds = approvalService.getApprovalUser(taskChildNode.getNodeUserList());
        //求并集
        ID[] mergedArray = ccTo != null ? Stream.concat(Arrays.stream(ccTo), ccUserIds.stream()).distinct().toArray(ID[]::new) : ccUserIds.toArray(new ID[0]);
        approvalTask.setCcTo(mergedArray);
        //流程审核历史
        approvalService.saveApprovalHistory(approvalTask, taskChildNode.getNodeName(), null, ApprovalConstant.APPROVAL_TYPE_SEND, approvalProcessDTO.getIsBacked(), null);
        //消息通知
        notificationService.addApprovalNotification(approvalTask.getCcTo(), approvalTask.getEntityId(), MessageEnum.APPROVAL_MSG_SEND);
    }
}
