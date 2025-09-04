package cn.granitech.util;

import cn.granitech.business.service.ApprovalService;
import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.NotificationService;
import cn.granitech.business.service.approval.ApprovalStrategy;
import cn.granitech.business.service.approval.ApproveApprovalStrategy;
import cn.granitech.business.service.approval.SendApprovalStrategy;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.constant.ApprovalConstant;
import cn.granitech.web.enumration.MessageEnum;
import cn.granitech.web.enumration.NotificationTypeEnum;
import cn.granitech.web.pojo.approval.ApprovalTask;
import cn.granitech.web.pojo.approval.dto.ApprovalProcessDTO;
import cn.granitech.web.pojo.approval.node.ChildNode;
import cn.granitech.web.pojo.approval.node.TaskChildNode;
import cn.granitech.web.pojo.filter.FilterItem;
import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 流程工具包
 *
 * @author Kan XiangGui
 * @date 2023-07-03
 * @Description
 */
@Component
public class ApprovalHelper {

    private static final Logger log = LoggerFactory.getLogger(ApprovalHelper.class);

    private ApprovalHelper() {

    }



    /**
     * 审核策略模式
     */
    private static final Map<Integer, ApprovalStrategy> strategyMap = new HashMap<>();

    static {
        //审核
        strategyMap.put(ApprovalConstant.APPROVAL_TYPE_APPROVE, new ApproveApprovalStrategy());
        //抄送人
        strategyMap.put(ApprovalConstant.APPROVAL_TYPE_SEND, new SendApprovalStrategy());
    }

    /**
     * 审核策略模式
     *
     * @param approvalTask       审核任务
     * @param taskChildNodeList  任务节点
     * @param approvalProcessDTO 审核批注对象
     */
    public static void doStrategy(ApprovalTask approvalTask, List<TaskChildNode> taskChildNodeList, ApprovalProcessDTO approvalProcessDTO) {
        CrudService crudService = SpringHelper.getBean(CrudService.class);
        ApprovalService approvalService = SpringHelper.getBean(ApprovalService.class);

        boolean isSkipApprove = false;
        while (approvalTask.getCurrentNode() < taskChildNodeList.size() && !isSkipApprove) {
            int nextNode = approvalTask.getCurrentNode() + 1;

            if (nextNode == taskChildNodeList.size()) {
                handleLastNode(approvalTask, taskChildNodeList, approvalProcessDTO);
                return;
            }

            // 处理下个审核节点
            TaskChildNode nextTaskNode = taskChildNodeList.get(nextNode);

            if (nextTaskNode.getType() == ApprovalConstant.APPROVAL_TYPE_APPROVE) {
                EntityRecord entityRecord = crudService.queryById(approvalTask.getEntityId());
                // 审核人
                List<ID> approverUserIds = approvalService.getApproverUserIdsByNodeType(nextTaskNode.getNodeRoleType(), nextTaskNode.getNodeRoleList(), entityRecord, nextTaskNode.getDeptLevel());

                // 存在审核人为空的情况，则跳过该审核节点
                if (approverUserIds.isEmpty()) {
                    handleEmptyApprover(approvalTask, nextNode, approvalService);
                    nextNode += 1;
                    // 处理最后节点
                    if (nextNode == taskChildNodeList.size()) {
                        approvalProcessDTO.setRemark(ApprovalConstant.APPROVAL_NO_USER);
                        handleLastNode(approvalTask, taskChildNodeList, approvalProcessDTO);
                        return;
                    }
                    nextTaskNode = taskChildNodeList.get(nextNode);
                }
            }

            executeApprovalStrategy(approvalTask, nextTaskNode, approvalProcessDTO);
            if (nextTaskNode.getType() == ApprovalConstant.APPROVAL_TYPE_APPROVE) {
                isSkipApprove = true;
            }

            approvalTask.setCurrentNode(nextNode);
        }
    }

    /**
     * 处理最后节点
     */
    private static void handleLastNode(ApprovalTask approvalTask, List<TaskChildNode> taskChildNodeList, ApprovalProcessDTO approvalProcessDTO) {
        if (approvalTask.getCurrentNode() == 0) {
            TaskChildNode nextTaskNode = taskChildNodeList.get(approvalTask.getCurrentNode());
            if(nextTaskNode.getType() != 1){
                executeApprovalStrategy(approvalTask, nextTaskNode, approvalProcessDTO);
            }
        }

        approvalTask.setStepName(ApprovalConstant.APPROVAL_STR_END);
        approvalTask.setCurrentNode(-1);
        approvalTask.setApprover(new ID[0]);
        approvalTask.setApprovalStatus(ApprovalConstant.APPROVAL_STATUS_COMPLETED);

        try{
            NotificationService notificationService = SpringHelper.getBean(NotificationService.class);

            //需要通知的人员
            Set<ID> sendTo = new HashSet<>();
            //添加任务发起人
            sendTo.add(approvalTask.getCreatedBy());
            //添加数据负责人
            EntityRecord record = notificationService.queryRecordById(approvalTask.getEntityId());
            if(record.getEntity().containsField(CommonFields.ownerUser)) {
                sendTo.add(record.getFieldValue(CommonFields.ownerUser));
            }
            //添加通知节点审批人
            for (int i = 0; i < taskChildNodeList.size(); i++) {
                if(!taskChildNodeList.get(i).isCompletedCC()){
                    continue;
                }
                String filter = String.format(" approvalTaskId = '%s' AND currentNode = %s  AND isBacked = false ",approvalTask.getApprovalTaskId().getId(),i);
                List<EntityRecord> entityRecords = notificationService.queryListRecord(SystemEntities.ApprovalHistory, filter, null, null, null, "approver");
                for (EntityRecord entityRecord : entityRecords) {
                    ID approver = entityRecord.getFieldValue("approver");
                    if(approver == null){
                        return;
                    }
                    sendTo.add(approver);
                }
            }

            // 完成通知
            sendTo.forEach(id -> {
                //给负责人发送消息
                String message = MessageEnum.APPROVAL_MSG_COMPLETED.getMessage(record.getEntity().getLabel(),record.getName());
                notificationService.addNotification(id, record.id(), NotificationTypeEnum.APPROVAL_NOTE, message);
            });

        }catch (Exception e){
            //消息异常不影响流程进行
            log.error("发送审批完成消息异常",e);
        }
    }

    // 处理审核人为空的情况
    private static void handleEmptyApprover(ApprovalTask approvalTask, int nextNode, ApprovalService approvalService) {
        approvalTask.setSignType(ApprovalConstant.APPROVAL_COUNTER_SIGN);
        approvalTask.setStepName(ApprovalConstant.APPROVAL_NO_USER);
        approvalTask.setApprover(new ID[0]);
        approvalTask.setCurrentNode(nextNode);
        approvalService.saveApprovalHistory(approvalTask, ApprovalConstant.APPROVAL_NO_USER, ApprovalConstant.APPROVAL_TYPE_APPROVE, false, null, null);
    }

    // 根据类型获取对应的ApprovalStrategy
    private static void executeApprovalStrategy(ApprovalTask approvalTask, TaskChildNode taskNode, ApprovalProcessDTO approvalProcessDTO) {
        int nodeType = taskNode.getType();
        ApprovalStrategy strategy = strategyMap.get(nodeType);
        if (strategy == null) {
            throw new IllegalArgumentException("Invalid task child node type.");
        }
        strategy.execute(approvalTask, taskNode, approvalProcessDTO);
    }



    /**
     * 获取指定流程节点
     *
     * @param childNode 流程节点对象
     * @param level     层级
     * @return
     */
    public static ChildNode getChildNode(ChildNode childNode, int level) {
        if (level == 0) {
            return childNode;
        } else {
            ChildNode sonNode = childNode.getChildNode();
            return getChildNode(sonNode, level - 1);
        }
    }

    /**
     * 获取审核状态过滤SQL
     * @return
     */
    public static String getFilterByStatus(ID entityId, int approvalStatus) {
        return String.format(" [entityId] = '%s'  AND [approvalStatus]=%d ", entityId, approvalStatus);
    }

    /**
     * 获取审核中心类型字段
     * @param type
     * @return
     */
    public static FilterItem getFieldNameByType(int type,String callerId) {
        if (StrUtil.isBlank(callerId)) {
            throw new IllegalArgumentException("用户信息不能为空！");
        }
        switch (type) {
            case 2:
                return new FilterItem("createdBy", "EQ", callerId);
            case 3:
                return new FilterItem("ccTo", "REF", "approvalTaskId", callerId);
            case 4:
                return new FilterItem("approvalTaskId", "APPROVED", null);
            default:
                return new FilterItem("approver", "REF", "approvalTaskId", callerId);
        }
    }
}
