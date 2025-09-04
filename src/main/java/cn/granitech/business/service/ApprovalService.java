package cn.granitech.business.service;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.plugins.workFlow.FlowRelatedService;
import cn.granitech.business.plugins.workFlow.MetaWorkFlowService;
import cn.granitech.business.plugins.trigger.TriggerService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.constant.ApprovalConstant;
import cn.granitech.web.enumration.MessageEnum;
import cn.granitech.web.enumration.OperationEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.enumration.TriggerWhenEnum;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.approval.*;
import cn.granitech.web.pojo.approval.dto.ApprovalProcessDTO;
import cn.granitech.web.pojo.approval.dto.ApprovalTaskOperationDTO;
import cn.granitech.web.pojo.approval.node.*;
import cn.granitech.web.pojo.approval.vo.*;
import cn.granitech.web.pojo.filter.Filter;
import cn.granitech.web.pojo.filter.FilterItem;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.net.IDN;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批流程
 *
 * @author Kan XiangGui
 * @date 2023-06-27
 * @Description
 */

@Service
public class ApprovalService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private static final String DATE_DESC_STR = " [createdOn]  DESC ";

    /**
     * 审批完成依旧允许修改的实体
     */
    private List<String> APPROVAL_MODIFIABLE_ENTITY = null;

    @Resource
    EntityManagerService entityManagerService;

    @Resource
    UserService userService;

    @Resource
    RevisionHistoryService revisionHistoryService;

    @Resource
    NotificationService notificationService;

    @Resource
    PluginService pluginService;

    @Resource
    CrudService crudService;

    @Resource
    SystemSetting systemSetting;


    /**
     * 审批中心去重实体
     */
    public List<Map<String, Object>> getEntityApprovalTaskList(int type) {
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(SystemEntities.ApprovalTask);
        querySchema.setSelectFields("approvalConfigId.entityCode");
        querySchema.setGroupBy("approvalConfigId.entityCode");

        List<FilterItem> filterItemList = new ArrayList<>();
        filterItemList.add(ApprovalHelper.getFieldNameByType(type, callerContext.getCallerId()));
        Filter filter = new Filter("AND", filterItemList);
        querySchema.setFilter(FilterHelper.toFilter(filter));

        List<Map<String, Object>> resultList = new ArrayList<>();
        List<Map<String, Object>> query = pm.createDataQuery().query(querySchema, null);

        for (Map<String, Object> map : query) {
            int entityCode = (int) map.get("approvalConfigId.entityCode");
            if(!pm.getMetadataManager().containsEntity(entityCode)){
                continue;
            }
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("entityCode", entityCode);
            resultMap.put("entityName", EntityHelper.getEntity(entityCode).getName());
            resultList.add(resultMap);
        }
        return resultList;
    }

    /**
     * 审批中的流程任务是否存在当前用户
     */
    public boolean containsApprover(ID recordId) {
        String filter = ApprovalHelper.getFilterByStatus(recordId, ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW);
        List<ApprovalTask> approvalTasks = super.queryListCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, DATE_DESC_STR, null);
        //找不到默认返回false
        if (approvalTasks == null || approvalTasks.isEmpty()) {
            return false;
        }
        Set<ID> approveSet = new HashSet<>();
        approvalTasks.forEach(task -> {
            if(task.getApprover()!=null){
                approveSet.addAll(Arrays.asList(task.getApprover()));
            }
        });
        return approveSet.contains(callerContext.getCallerID());
    }

    /**
     * 当前用户是否审批过
     */
    public boolean containsApproved(ID recordId) {
        String filter = String.format(" entityId = '%s' AND  %s ", recordId.getId(), OperationEnum.APPROVED.getSearch(new FilterItem()));
        List<ApprovalTask> approvalTasks = super.queryListCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, DATE_DESC_STR, null);
        return approvalTasks != null && !approvalTasks.isEmpty();
    }

    /**
     * 审批任务抄送是否存在当前用户
     */
    public boolean containsCC(ID recordId) {
        String filter = String.format(" [entityId] = '%s' ", recordId.toString());;
        ApprovalTask approvalTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, DATE_DESC_STR);

        //找不到默认返回false
        if (approvalTask == null || approvalTask.getCcTo() == null) {
            return false;
        }

        //当前审核人（包括转审、加签）
        Set<ID> approveSet = new HashSet<>(Arrays.asList(approvalTask.getCcTo()));
        return approveSet.contains(callerContext.getCallerID());
    }

    /**
     * 获取实体类可用的流程配置
     *
     * @param recordId
     * @return
     */
    public List<Map<String, Object>> getEntityApprovalConfigList(ID recordId) {
        String filter = String.format("[entityCode] = '%s' and   isDisabled =0   and approvalFlowId is not null", recordId.getEntityCode());
        List<EntityRecord> flowNameList = queryListRecord(SystemEntities.ApprovalConfig, filter, null, null, null);
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (EntityRecord entityRecord : flowNameList) {
            ID approvalFlowId = entityRecord.getFieldValue("approvalFlowId");
            //查询流程定义
            EntityRecord approvalFlow = queryRecordById(approvalFlowId);
            AssertHelper.isNotNull(approvalFlow, "未找到对应的流程定义flowId=" + approvalFlowId);

            //流程定义json
            FlowRootNode flowRootNode = JsonHelper.readJsonValue(approvalFlow.getFieldValue("flowDefinition"), new TypeReference<FlowRootNode>() {
            });
            EntityRecord findRecord = findStartNodeRecord(recordId, flowRootNode);
            //不符合条件则跳过
            if (findRecord == null) {
                continue;
            }
            Map<String, Object> configMap = entityRecord.getValuesMap();
            resultList.add(configMap);

            //获取节点是否运行自选(目前只支持基础审批流)
            int flowType = entityRecord.getFieldValue("flowType");
            if(ApprovalConstant.FLOW_TYPE_EASY == flowType){
                //只要有一个开始节点设置了允许自选，在提交审批的时候就可以自选
                //调用组装任务方法，获取第一步节点
                List<TaskChildNode> taskChildNodeList = new ArrayList<>();
                addTaskChildNodes(taskChildNodeList, findRecord, flowRootNode.getNodeConfig().getChildNode());
                if(taskChildNodeList.isEmpty()){
                    continue;
                }
                TaskChildNode taskChildNode = taskChildNodeList.get(0);
                configMap.put("userSelectFlag",taskChildNode.isUserSelectFlag());
            }else{
                configMap.put("userSelectFlag",flowRootNode.getNodeConfig().getUserSelectFlag());
            }
        }
        return resultList;
    }


    /**
     * 获取实体的流程配置
     * @param entityName 实体code
     * @return
     */
    public List<Map<String, Object>> getApprovalConfigByEntity(String entityName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        String filter = String.format("[entityCode] = '%s' and isDisabled =0 and approvalFlowId is not null", entity.getEntityCode());
        List<EntityRecord> flowNameList = queryListRecord(SystemEntities.ApprovalConfig, filter, null, null, null);
        return flowNameList.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList());
    }



    /**
     * 查找符合发起节点条件 数据
     */
    public EntityRecord findStartNodeRecord(ID recordId, FlowRootNode flowRootNode) {
        NodeConfig nodeConfig = flowRootNode.getNodeConfig();
        //发起节点的过滤条件
        String nodeFilter = FilterHelper.toFilter(nodeConfig.getFilter());
        String flowFilter = nodeFilter.isEmpty() ? "1=1" : nodeFilter;

        Entity entity = EntityHelper.getEntity(recordId.getEntityCode());
        String entityIdFieldName = entity.getIdField().getName();

        String findRecordFilter = flowFilter + String.format(" AND [%s] = '%s'", entityIdFieldName, recordId);

        EntityRecord findRecord = queryOneRecord(entity.getName(), findRecordFilter, null, null);

        if(findRecord != null){
            //检查当前用户是否可以发起审批
            switch (nodeConfig.getNodeRoleType()) {
                case ApprovalConstant.APPROVAL_USER_SELF:
                    // 记录所属用户
                    ID ownerUser;
                    if(entity.containsField(CommonFields.ownerUser)){
                        ownerUser = findRecord.getFieldValue(CommonFields.ownerUser);
                    }else{
                        ownerUser = findRecord.getFieldValue(CommonFields.createdBy);
                    }
                    if(ownerUser == null || !ownerUser.equals(callerContext.getCallerID())){
                        return null;
                    }
                    break;
                case ApprovalConstant.APPROVAL_USER_APPOINT:
                    // 指定用户
                    List<ID> approvalUser = getApprovalUser(nodeConfig.getNodeRoleList());
                    if(approvalUser.isEmpty() || !approvalUser.contains(callerContext.getCallerID())){
                        return null;
                    }
            }
        }

        return findRecord;
    }


    /**
     * 获取当前记录审核内容
     *
     * @param recordId
     * @return
     */
    public RecordApprovalState recordApprovalState(ID recordId) {

        Entity entity = EntityHelper.getEntity(recordId.getEntityCode());
        //无审核模块功能
        if (!MetadataHelper.hasApprovalField(entity)) {
            return null;
        }

        RecordApprovalState recordState = new RecordApprovalState();
        recordState.setRecordId(recordId);

        EntityRecord entityRecord = queryRecordById(recordId);
        if(entityRecord == null || !callerContext.checkUpdateRight(entityRecord)){
            recordState.setQueryHistory(true);
            return recordState;
        }
        //填充审批状态
        Integer approvalStatus = entityRecord.getFieldValue(CommonFields.approvalStatus);
        ID approvalConfigId = entityRecord.getFieldValue(CommonFields.approvalConfigId);
        approvalStatus = approvalStatus == null ? ApprovalConstant.APPROVAL_STATUS_PENDING : approvalStatus;
        recordState.setApprovalStatus(approvalStatus);


        //填充审批任务相关
        if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW) {
            //审核中 填充审批信息相关
            String filter = String.format(" [entityId] = '%s' and  [approvalStatus] = '%s' ", recordId, ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW);
            List<ApprovalTask> approvalTasks = super.queryListCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, null, null);
            if (approvalTasks == null || approvalTasks.isEmpty()) {
                recordState.setQueryHistory(true);
                recordState.setRevokeApproval(true);
                return recordState;
            }
            //检查基础审批的发起人是否是当前用户
            if (approvalTasks.size() == 1 && StringUtils.isBlank(approvalTasks.get(0).getWfProcInsId())
                    && approvalTasks.get(0).getCreatedBy().equals(callerContext.getCallerID())) {
                recordState.setWithdrawApproval(true);
            }
            recordState.setApprovalTaskId(approvalTasks.get(0).getApprovalTaskId());
            approvalTasks = approvalTasks.stream().filter(approvalTask -> Arrays.asList(approvalTask.getApprover()).contains(callerContext.getCallerID())).collect(Collectors.toList());
            if (approvalTasks.size() == 1) {
                //单个任务
                recordState.setImApproval(true);
                recordState.setApprovalTaskId(approvalTasks.get(0).getApprovalTaskId());
            } else if (approvalTasks.size() > 1) {
                //并行任务下，一个人可能会存在多个任务，将任务返回前端让客户选择
                recordState.setImApproval(true);
                recordState.setParallelTasks(approvalTasks);
            }
            if (!approvalTasks.isEmpty() && StrUtil.isNotBlank(approvalTasks.get(0).getWfProcInsId())) {
                //复杂工作流变量
                MetaWorkFlowService metaWfService = pluginService.getMetaWfService();
                if (metaWfService != null) {
                    //如果并行任务，获取第一个任务的变量
                    Map<String, Object> variables = metaWfService.getProcessVariables(approvalTasks.get(0).getWfProcInsId());
                    variables.put("processInstanceId",approvalTasks.get(0).getWfProcInsId());
                    recordState.setFlowVariables(variables);

                    //检查复杂审批的发起人是否是当前用户
                    String initiator = (String) variables.get("initiator");
                    if (StringUtils.isNotBlank(initiator) && initiator.equals(callerContext.getCallerId())) {
                        recordState.setWithdrawApproval(true);
                    }

                }
            }
        } else if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_COMPLETED) {
            if(getModifiableEntityList().contains(entity.getName())){
                //实体审核完成依然可以修改数据
                recordState.setUpdateRecord(true);
            }
            //已完成 检查当前用户是否可以撤销
            recordState.setRevokeApproval(approvalConfigId != null && callerContext.checkSystemRight(SystemRightEnum.APPROVAL_REVOCATION_MANAGE));
        } else if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_DISCONTINUE
                || approvalStatus == ApprovalConstant.APPROVAL_STATUS_SUSPENDED) {
            //挂起和中止无法进行任何审批操作
        }else {
            recordState.setUpdateRecord(true);
            //其他状态可提交审核，获取审批流程相关
            List<Map<String, Object>> approvalConfigList = getEntityApprovalConfigList(recordId);
            if (!approvalConfigList.isEmpty()) {
                recordState.setStartApproval(true);
            }
        }
        //是否显示历史记录
        recordState.setQueryHistory(approvalConfigId != null && approvalStatus  != ApprovalConstant.APPROVAL_STATUS_PENDING);
        return recordState;
    }


    /**
     * 审核记录删除校验
     *
     * @param entityRecord
     * @return
     */
    public void checkApprovalDelRight(EntityRecord entityRecord) {

        if (!entityRecord.getEntity().containsField(CommonFields.approvalStatus)) {
            return;
        }

        Integer approvalStatus = entityRecord.getFieldValue(CommonFields.approvalStatus);

        if (approvalStatus == null) {
            return;
        }
        if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW) {
            log.info("审核中记录不能删除,id={}", entityRecord.id());
            throw new ServiceException("记录正在审批中，禁止删除");
        }
        if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_COMPLETED) {
            log.info("审核完成记录不能删除,id={}", entityRecord.id());
            throw new ServiceException("记录已完成审批，禁止删除");
        }
    }

    /**
     * 审核修改记录校验
     *
     * @param entityRecord
     * @return
     */
    public void checkFieldsApprovalRight(EntityRecord entityRecord) {
        Map<String, Object> valuesMap = entityRecord.getValuesMap();
        if (!entityRecord.getEntity().containsField(CommonFields.approvalStatus)) {
            return;
        }
        Integer approvalStatus = entityRecord.getFieldValue(CommonFields.approvalStatus);

        if (approvalStatus == null) {
            return;
        }

        if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_COMPLETED) {
            //检查实体是否审批完成后依然可以修改
            if(getModifiableEntityList().contains(entityRecord.getEntity().getName())){
                return;
            }
            log.info("审核完成记录不能编辑,id={}", entityRecord.id());
            throw new ServiceException("记录已完成审批，禁止编辑");
        }

        if (approvalStatus != ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW) {
            return;
        }

        //可修改字段
        List<Map<String, Object>> ableFields = currentShowAbleFields(entityRecord.id());
        //记录中要修改的字段
        Set<String> modifiedFieldSet = entityRecord.getModifiedFieldSet();
        Set<String> checkAbleFieldSet = new HashSet<>();
        //校验必填字段
        for (Map<String, Object> ableField : ableFields) {
            String name = (String) ableField.get("name");
            checkAbleFieldSet.add(name);
            Boolean isRequired = ableField.get("isRequired") != null && (Boolean) ableField.get("isRequired");
            if (isRequired && valuesMap.containsKey(name) && entityRecord.getFieldValue(name) == null) {
                String label = (String) ableField.get("label");
                throw new ServiceException("%s字段不能为空！", label);
            }
        }
        //移除不能修改的字段
        modifiedFieldSet.retainAll(checkAbleFieldSet);
    }

    /**
     * 获取流程可查看字段
     *
     * @param entityId 实体类
     * @return
     */
    public List<Map<String, Object>> currentShowAbleFields(ID entityId) {
        String filter = ApprovalHelper.getFilterByStatus(entityId, ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW);
        //获取当前任务流程
        ApprovalTask approvalTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, DATE_DESC_STR);
        AssertHelper.isNotNull(approvalTask, "未找到对应的流程记录或者流程已撤销");
        if(StringUtils.isNotBlank(approvalTask.getWfTaskId())){
            //复杂工作流走插件查询
            MetaWorkFlowService metaWfService = pluginService.getMetaWfService();
            if(metaWfService != null){
                Object userTask = metaWfService.getUserTask(approvalTask.getApprovalTaskId());
                if(userTask != null){
                    JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(userTask));
                    Object modifiableFields = jsonObject.get("modifiableFields");
                    return (List<Map<String, Object>>) modifiableFields;
                }
            }
            return new ArrayList<>();
        }
        Integer currentNode = approvalTask.getCurrentNode();
        //节点
        List<TaskChildNode> taskChildNodes = JsonHelper.readJsonValue(approvalTask.getAttrMore(), new TypeReference<List<TaskChildNode>>() {
        });
        if(taskChildNodes == null){
            return new ArrayList<>();
        }
        TaskChildNode taskChildNode = taskChildNodes.get(currentNode);
        return taskChildNode.getModifiableFields();
    }

    /**
     * 流程撤销
     *
     * @param entityId 实体ID
     */
    @Transactional
    public void approvalRevocation(ID entityId) {
        String filter = ApprovalHelper.getFilterByStatus(entityId, ApprovalConstant.APPROVAL_STATUS_COMPLETED);
        ApprovalTask approvalTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, DATE_DESC_STR);
        if(approvalTask == null){
            //修改实体流程信息
            updateEntityApprovalInfo(entityId, null, ApprovalConstant.APPROVAL_STATUS_REVOCATION, "撤销");
            return;
        }
        //是否是系统撤销
        AssertHelper.isTrue(callerContext.checkSystemRight(SystemRightEnum.APPROVAL_REVOCATION_MANAGE), "暂无权限撤销流程！");
        approvalTask.setApprovalStatus(ApprovalConstant.APPROVAL_STATUS_REVOCATION);
        approvalTask.setStepName("流程已撤销");
        approvalTask.setCurrentNode(-1);
        approvalTask.setApprover(new ID[0]);
        approvalTask.setApprovalOn(new Date());
        super.saveOrUpdateRecord(SystemEntities.ApprovalTask, approvalTask.getApprovalTaskId(), approvalTask);
        //修改实体流程信息
        updateEntityApprovalInfo(approvalTask.getEntityId(), null, approvalTask.getApprovalStatus(), "撤销");
        //保存撤销历史记录
        saveApprovalHistory(approvalTask, approvalTask.getStepName(), null, ApprovalConstant.APPROVAL_TYPE_APPROVE_REVOKE, true, null);
        //实体类流转历史记录
        revisionHistoryService.insertApprovalHistory(entityId, null);
        //撤销消息通知
        notificationService.addApprovalNotification(approvalTask.getEntityId(), MessageEnum.APPROVAL_MSG_REVOCATION, approvalTask.getCreatedBy());
        //撤销触发器
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null) {
            triggerService.executeTrigger(TriggerWhenEnum.REVOKED, approvalTask.getEntityId(), triggerService.getTriggerLock());
        }

        //同步更新关联数据的审批状态
        updateCascadeApprovalStatus(approvalTask.getEntityId(),approvalTask.getApprovalFlowId(),approvalTask.getApprovalStatus());


    }

    /**
     * 获取任务详细
     *
     * @param entityId
     */
    public Map<String,Object> getTaskDetailsById(ID entityId) {
        Map<String,Object> resultMap = new HashMap<>();
        List<ApprovalStepsVO> approvalStepsVOList = new ArrayList<>();
        resultMap.put("approvalStepsList",approvalStepsVOList);
        String filter = String.format(" [entityId] = :entityId ");
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("entityId", entityId);

        ApprovalTask approvalTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, paramMap, DATE_DESC_STR);
        AssertHelper.isNotNull(approvalTask, "未找到对应的流程记录");
        resultMap.put("approvalTask",approvalTask);
        addStartSteps(approvalStepsVOList, approvalTask);
        //判断是否是复杂工作流
        String wfProcInsIdId = approvalTask.getWfProcInsId();
        if (StrUtil.isNotBlank(wfProcInsIdId)) {
            resultMap.put("flowType",2);
            MetaWorkFlowService metaWfService = pluginService.getMetaWfService();
            if (metaWfService != null) {
                //获取发起人和发起时间
                ApprovalTask firstTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, String.format(" wfProcInsId = '%s'",wfProcInsIdId), null, " createdOn asc");
                if(firstTask != null){
                    approvalStepsVOList.get(0).setCreatedOn(firstTask.getCreatedOn());
                    approvalStepsVOList.get(0).setStepUserName(pm.getQueryCache().getIDName(firstTask.getCreatedBy().toString()).getName());
                }

                List<ApprovalStepsVO> wfApprovalStepsVOList = metaWfService.getApprovalStepsVOList(wfProcInsIdId, approvalTask);
                approvalStepsVOList.addAll(wfApprovalStepsVOList);
            }else{
                throw new ServiceException("复杂工作流插件未安装，查询失败！");
            }
        } else {
            resultMap.put("flowType",1);
            List<TaskChildNode> taskChildNodes = JsonHelper.readJsonValue(approvalTask.getAttrMore(), new TypeReference<List<TaskChildNode>>() {
            });
            String hisFilter = String.format(" [approvalTaskId]= '%s'  and [nodeType] != %d ", approvalTask.getApprovalTaskId(), ApprovalConstant.APPROVAL_TYPE_SEND);
            List<ApprovalHistory> historyList = super.queryListCustomPojo(ApprovalHistory.class, SystemEntities.ApprovalHistory, hisFilter, null, null, null);
            //历史节点
            addApprovalHistorySteps(approvalStepsVOList, taskChildNodes, historyList);
            Integer currentNode = approvalTask.getCurrentNode();
            //审核中的流程
            if (ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW == approvalTask.getApprovalStatus()) {
                TaskChildNode taskChildNode = taskChildNodes.get(currentNode);
                //当前审核人
                ID[] taskApproves = approvalTask.getApprover();
                for (ID id : taskApproves) {
                    ApprovalStepsVO approvalStepsVO = createApprovalStepForOngoing(taskChildNode, approvalTask, id);
                    approvalStepsVOList.add(approvalStepsVO);
                }
            } else {
                ApprovalStepsVO endStepsVO = new ApprovalStepsVO();
                endStepsVO.setStepName(ApprovalConstant.APPROVAL_STR_END);
                endStepsVO.setState(ApprovalConstant.APPROVAL_TYPE_APPROVE_END);
                approvalStepsVOList.add(endStepsVO);
            }
        }
        // 按照时间排序，state为null放在第一个,0的放最后
        approvalStepsVOList.sort(Comparator.comparing((ApprovalStepsVO vo) -> vo.getState() == null ? -1 :(vo.getState()  == 0 ?9999 : vo.getState()))
                .thenComparing(vo -> vo.getCreatedOn() == null ? new Date() : vo.getCreatedOn()).thenComparing(ApprovalStepsVO::getState));
        return resultMap;
    }


    /**
     * 流程转审或加签
     *
     * @param approvalTaskOperationDTO
     */
    public void taskOperation(ApprovalTaskOperationDTO approvalTaskOperationDTO) {
        String filter = ApprovalHelper.getFilterByStatus(approvalTaskOperationDTO.getEntityId(), ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW);
        ApprovalTask approvalTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, null);
        AssertHelper.isNotNull(approvalTask, "未找到对应的流程记录或者流程已结束");
        //当前审核人数组
        Set<ID> approveSet = new HashSet<>(Arrays.asList(approvalTask.getApprover()));
        List<ID> operationUserList = getApprovalUser(approvalTaskOperationDTO.getNodeRoleList());
        for (ID id : approveSet) {
            if (operationUserList.contains(id)) {
                throw new ServiceException("%s已存在审核人!", userService.getUserName(id));
            }
        }
        List<TaskChildNode> taskChildNodes = JsonHelper.readJsonValue(approvalTask.getAttrMore(), new TypeReference<List<TaskChildNode>>() {
        });
        TaskChildNode currentChildNode = taskChildNodes.get(approvalTask.getCurrentNode());
        //转审
        if (approvalTaskOperationDTO.getType() == ApprovalConstant.APPROVAL_OPERATION_REFERRAL) {
            approveSet.remove(ID.valueOf(callerContext.getCallerId()));
            List<NodeRole> referralUserList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(currentChildNode.getReferralUserList())) {
                referralUserList = currentChildNode.getReferralUserList();
            }
            referralUserList.addAll(approvalTaskOperationDTO.getNodeRoleList());
            currentChildNode.setReferralUserList(referralUserList);
        } else if (approvalTaskOperationDTO.getType() == ApprovalConstant.APPROVAL_OPERATION_SIGN) {
            //加签
            List<NodeRole> signUserList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(currentChildNode.getSignUserList())) {
                signUserList = currentChildNode.getSignUserList();
            }
            signUserList.addAll(approvalTaskOperationDTO.getNodeRoleList());
            currentChildNode.setSignUserList(signUserList);
        }
        approveSet.addAll(operationUserList);
        approvalTask.setApprover(approveSet.toArray(new ID[0]));
        approvalTask.setAttrMore(JsonHelper.writeObjectAsString(taskChildNodes));
        //修改实体流程信息
        super.saveOrUpdateRecord(SystemEntities.ApprovalTask, approvalTask.getApprovalTaskId(), approvalTask);
        //加签或者转审消息通知
        MessageEnum messageEnum = approvalTaskOperationDTO.getType() == ApprovalConstant.APPROVAL_OPERATION_REFERRAL ? MessageEnum.APPROVAL_MSG_REFERRAL : MessageEnum.APPROVAL_MSG_SIGN;
        notificationService.addApprovalNotification(operationUserList.toArray(new ID[0]), approvalTask.getEntityId(), messageEnum);
    }


    /**
     * 修改指定流程审批人
     */
    @Transactional
    public void updateApprovalUser(ID approvalTaskId, List<ID> approvalUserList) {
        approvalUserList = approvalUserList.stream().filter(id -> id != null && id.getEntityCode() == SystemEntityCodes.USER_CODE).collect(Collectors.toList());
        if(approvalUserList.isEmpty()){
            throw new ServiceException("参数异常！");
        }
        EntityRecord approvalTask = super.queryRecordById(approvalTaskId);

        String wfTaskId = approvalTask.getFieldValue("wfTaskId");

        List<ID> approverIdList = Arrays.asList(approvalTask.getFieldValue("approver"));
        List<ID> newUserIds = approvalUserList.stream().filter(id -> !approverIdList.contains(id)).collect(Collectors.toList());

        List<ID> finalApprovalUserList = approvalUserList;
        List<ID> deleteUserIds = approverIdList.stream().filter(id -> !finalApprovalUserList.contains(id)).collect(Collectors.toList());

        if(StringUtils.isNotBlank(wfTaskId)){
            MetaWorkFlowService metaWfService = pluginService.getMetaWfService();
            if (metaWfService != null) {
                metaWfService.updateApprovalUser(wfTaskId,newUserIds,deleteUserIds);
            }
        }else{
            //设置转审标记
            List<TaskChildNode> taskChildNodes = JsonHelper.readJsonValue(approvalTask.getFieldValue("attrMore"), new TypeReference<List<TaskChildNode>>() {
            });
            TaskChildNode currentChildNode = taskChildNodes.get(approvalTask.getFieldValue("currentNode"));
            currentChildNode.setReferralUserList(newUserIds.stream().map(NodeRole::new).collect(Collectors.toList()));
            approvalTask.setFieldValue("attrMore",JsonHelper.writeObjectAsString(taskChildNodes));
        }
        //保存修改
        approvalTask.setFieldValue("approver",approvalUserList.toArray(new ID[0]));
        super.saveOrUpdateRecord(approvalTaskId,approvalTask);

        ID entityId = approvalTask.getFieldValue("entityId");
        //发送通知
        notificationService.addApprovalNotification(newUserIds.toArray(new ID[0]), entityId, MessageEnum.APPROVAL_MSG_REFERRAL);
    }

    /**
     * 获取指定流程任务节点
     *
     * @param approvalTaskId 任务ID
     * @return
     */
    public TaskChildNode getApprovalTaskById(ID approvalTaskId) {
        ApprovalTask approvalTask;
        if (approvalTaskId.getEntityCode() == SystemEntityCodes.APPROVAL_TASK_CODE) {
            //审批任务ID
            approvalTask = super.queryOneCustomPojoById(ApprovalTask.class, approvalTaskId);
        } else {
            //审核中的实体ID
            String filter = ApprovalHelper.getFilterByStatus(approvalTaskId, ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW);
            approvalTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, null);
        }
        AssertHelper.isNotNull(approvalTask, "未找到流程任务节点!");
        boolean isReviewStatus = ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW == approvalTask.getApprovalStatus();
        AssertHelper.isTrue(isReviewStatus, "流程已经结束!");

        //判断是否是复杂工作流
        String wfProcInsIdId = approvalTask.getWfProcInsId();
        if (StrUtil.isNotBlank(wfProcInsIdId)) {
            MetaWorkFlowService metaWfService = pluginService.getMetaWfService();
            if (metaWfService != null) {
                Object userTask = metaWfService.getUserTask(approvalTaskId);
                TaskChildNode taskChildNode = new TaskChildNode();
                taskChildNode.setFlowType(ApprovalConstant.FLOW_TYPE_COMPLEX);
                taskChildNode.setEntityCode(approvalTask.getEntityId().getEntityCode());
                taskChildNode.setType(ApprovalConstant.APPROVAL_TYPE_APPROVE);
                taskChildNode.setWfUseTask(userTask);
                return taskChildNode;
            }
        }

        List<TaskChildNode> taskChildNodes = JsonHelper.readJsonValue(approvalTask.getAttrMore(), new TypeReference<List<TaskChildNode>>() {
        });
        TaskChildNode taskChildNode = taskChildNodes.get(approvalTask.getCurrentNode());
        taskChildNode.setEntityCode(approvalTask.getEntityId().getEntityCode());
        taskChildNode.setFlowType(ApprovalConstant.FLOW_TYPE_EASY);
        return taskChildNode;
    }

    /**
     * 获取流程配置去重实体
     *
     * @return
     */
    public List<ApprovalConfigEntityVO> getAllApprovalConfigEntity() {
        List<ApprovalConfig> approvalTaskList = super.queryListCustomPojo(ApprovalConfig.class, SystemEntities.ApprovalConfig, null, null, null, null, ApprovalConstant.APPROVAL_ENTITY_CODE_KEY);
        //去重实体类
        List<Integer> entityCodeList = approvalTaskList.stream().map(ApprovalConfig::getEntityCode).distinct().collect(Collectors.toList());
        List<ApprovalConfigEntityVO> entityVOList = new ArrayList<>();
        for (Integer entityCode : entityCodeList) {
            Entity entity = entityManagerService.getMetadataManager().getEntity(entityCode);
            if (entity == null) {
                continue;
            }
            ApprovalConfigEntityVO approvalConfigEntityVO = new ApprovalConfigEntityVO();
            approvalConfigEntityVO.setEntityCode(entity.getEntityCode());
            approvalConfigEntityVO.setLabel(entity.getLabel());
            approvalConfigEntityVO.setEntityName(entity.getName());
            entityVOList.add(approvalConfigEntityVO);
        }
        return entityVOList;
    }

    /**
     * 审批流转
     */
    @Transactional(propagation = Propagation.NESTED)
    public ApprovalTask approvalProcess(ApprovalProcessDTO approvalProcessDTO) {
        String filter = ApprovalHelper.getFilterByStatus(ID.valueOf(approvalProcessDTO.getEntityId()), ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW);
        ApprovalTask approvalTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, null, null);
        AssertHelper.isNotNull(approvalTask, "未找到对应的流程记录或者流程已结束");
        String hisFilter = String.format(" [currentNode] = '%s'  AND [approver]= '%s' AND [approvalTaskId]= '%s'  ", approvalTask.getCurrentNode(), callerContext.getCallerId(), approvalTask.getApprovalTaskId());
        ApprovalHistory history = super.queryOneCustomPojo(ApprovalHistory.class, SystemEntities.ApprovalHistory, hisFilter, null, null);
        AssertHelper.isNull(history, "你已经提交过审核了，请勿重复提交！");
        List<TaskChildNode> taskChildNodes = JsonHelper.readJsonValue(approvalTask.getAttrMore(), new TypeReference<List<TaskChildNode>>() {
        });
        processApprovalTask(approvalTask, taskChildNodes, approvalProcessDTO, false);
        return approvalTask;
    }

    /**
     * 启动流程
     * approvalConfigId可以指定流程启动，若无则按最新的流程配置
     *
     * @param approvalConfigId 流程配置ID
     * @param entityId         关联实例ID
     * @return
     */
    @Transactional(propagation = Propagation.NESTED)
    public ApprovalTask startApproval(ID approvalConfigId, ID entityId, StartApproval startApproval) {
        //校验是否存在流程
        isExistApproval(entityId);
        //查询流程配置
        ApprovalConfig approvalConfig = getLastApprovalConfig(approvalConfigId, entityId);
        AssertHelper.isNotNull(approvalConfig, "未找到对应的流程配置configId=" + approvalConfigId);
        approvalConfigId = approvalConfig.getApprovalConfigId();
        //查询流程定义
        ApprovalFlow approvalFlow = super.queryOneCustomPojoById(ApprovalFlow.class, approvalConfig.getApprovalFlowId());
        AssertHelper.isNotNull(approvalFlow, "未找到对应的流程定义flowId=" + approvalConfig.getApprovalFlowId());
        //流程定义json
        FlowRootNode flowRootNode = JsonHelper.readJsonValue(approvalFlow.getFlowDefinition(), new TypeReference<FlowRootNode>() {
        });
        // 获取记录对象
        EntityRecord entityRecord = findStartNodeRecord(entityId, flowRootNode);
        if (entityRecord == null) {
            throw new ServiceException("选择流程已变更，您没有权限提交当前流程！");
        }
        //校验是否有权限审核
        AssertHelper.isTrue(isSubmitApprovalPermissions(flowRootNode.getNodeConfig().getNodeRoleType(), flowRootNode.getNodeConfig().getNodeRoleList(), entityRecord, 0), "您无权提交审核！");
        ApprovalTask approvalTask = new ApprovalTask();
        approvalTask.setApprovalFlowId(approvalFlow.getApprovalFlowId());
        approvalTask.setEntityId(entityId);
        approvalTask.setApprovalConfigId(approvalConfigId);
        approvalTask.setApprovalUser(ID.valueOf(callerContext.getCallerId()));
        ChildNode firstNode = getFirstNode(flowRootNode.getNodeConfig().getChildNode(), entityRecord);
        //无审核节点
        if (firstNode == null) {
            setNoApprovalNodeAttributes(approvalTask);
        } else {
            setApprovalNodeAttributes(approvalTask, firstNode, entityRecord, flowRootNode);
        }
        //增加自选审批人
        if (startApproval != null && startApproval.getOptionalApprovals() != null && !startApproval.getOptionalApprovals().isEmpty()) {
            Set<ID> approverSet = Arrays.stream(approvalTask.getApprover()).collect(Collectors.toSet());
            approverSet.addAll(startApproval.getOptionalApprovals());
            approvalTask.setApprover(approverSet.toArray(new ID[0]));
        }
        approvalTask.setApprovalOn(new Date());
        approvalTask.setApprovalTaskId(super.saveOrUpdateRecord(SystemEntities.ApprovalTask, null, approvalTask));
        //保存流程历史
//        saveApprovalHistory(approvalTask, flowRootNode.getNodeConfig().getNodeName(), flowRootNode.getNodeConfig().getType(), false, null);
        //流程运行计数统计
        statisticsConfigStateTotal(approvalConfigId.toString());
        //修改实体流程信息
        updateEntityApprovalInfo(entityId, approvalConfigId, approvalTask.getApprovalStatus(), null);
        //审核人通知
        notificationService.addApprovalNotification(approvalTask.getApprover(), approvalTask.getEntityId(), MessageEnum.APPROVAL_MSG_REVIEW);

        //同步更新关联数据的审批状态
        updateCascadeApprovalStatus(approvalTask.getEntityId(),approvalTask.getApprovalFlowId(),approvalTask.getApprovalStatus());

        if (approvalTask.getApprover() == null || approvalTask.getApprover().length == 0) {
            List<TaskChildNode> taskChildNodes = JsonHelper.readJsonValue(approvalTask.getAttrMore(), new TypeReference<List<TaskChildNode>>() {
            });
            //无审核人，自动审核
            processApprovalTask(approvalTask, taskChildNodes, new ApprovalProcessDTO(entityId.getId(), "暂无审核人,自动审核同意！", false), true);
        }

        //审核提交触发器
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null) {
            triggerService.executeTrigger(TriggerWhenEnum.SUBMIT, approvalTask.getEntityId(), triggerService.getTriggerLock());
        }

        return approvalTask;
    }

    private ChildNode getFirstNode(ChildNode childNode, EntityRecord entityRecord) {
        if(childNode == null || childNode.getType() == ApprovalConstant.APPROVAL_TYPE_APPROVE){
            return childNode;
        }
        if(childNode.getType() == ApprovalConstant.APPROVAL_TYPE_ROUTE){
            //条件节点
            ConditionNodes eligibleConditionNode = findEligibleConditionNode(childNode.getConditionNodes(), entityRecord);
            return getFirstNode(eligibleConditionNode == null ? null : eligibleConditionNode.getChildNode(),entityRecord);
        }else if(childNode.getType() == ApprovalConstant.APPROVAL_TYPE_SEND){
            //抄送节点
            List<NodeRole> nodeUserList = childNode.getNodeUserList();
            if(nodeUserList != null){
                List<ID> userIdList = userService.getUserListByIds(nodeUserList.stream().map(NodeRole::getId).map(Object::toString).collect(Collectors.toList()));
                notificationService.addApprovalNotification(userIdList.toArray(new ID[0]),entityRecord.id(),MessageEnum.APPROVAL_MSG_SEND);
            }
            return getFirstNode(childNode.getChildNode(),entityRecord);
        }
        return null;
    }

    /**
     * 无审核节点赋值
     *
     * @param approvalTask
     */
    private void setNoApprovalNodeAttributes(ApprovalTask approvalTask) {
        approvalTask.setStepName("无审核节点，流程结束！");
        approvalTask.setApprovalStatus(ApprovalConstant.APPROVAL_STATUS_COMPLETED);
        approvalTask.setSignType(ApprovalConstant.APPROVAL_COUNTER_SIGN);
        approvalTask.setCurrentNode(-1);
        approvalTask.setAttrMore(ApprovalConstant.NO_APPROVAL_NODE_JSON);
    }

    /**
     * 审核节点赋值
     */
    private void setApprovalNodeAttributes(ApprovalTask approvalTask, ChildNode firstNode, EntityRecord entityRecord, FlowRootNode flowRootNode) {
        approvalTask.setStepName(firstNode.getNodeName());

        List<ID> approverUserIds = getApproverUserIdsByNodeType(firstNode.getNodeRoleType(), firstNode.getNodeRoleList(), entityRecord, firstNode.getDeptLevel());
        approvalTask.setApprover(approverUserIds.toArray(new ID[0]));

        approvalTask.setSignType(firstNode.getMultiPersonApproval());
        //组装所有要走流程节点
        List<TaskChildNode> taskChildNodeList = new ArrayList<>();
        addTaskChildNodes(taskChildNodeList, entityRecord, firstNode);
        approvalTask.setAttrMore(JsonHelper.writeObjectAsString(taskChildNodeList));
        approvalTask.setCurrentNode(0);
        approvalTask.setApprovalStatus(ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW);
    }

    /**
     * 根据审批类型用户集合
     */
    public List<ID> getApproverUserIdsByNodeType(int nodeRoleType, List<NodeRole> nodeRoleList, EntityRecord entityRecord, int deptLevel) {
        List<ID> approveUserIds = new ArrayList<>();

        switch (nodeRoleType) {
            case ApprovalConstant.APPROVAL_USER_SELF:
                // 发起人
                approveUserIds.add(entityRecord.getFieldValue(CommonFields.createdBy));
                break;
            case ApprovalConstant.APPROVAL_USER_APPOINT:
                // 指定人
                approveUserIds.addAll(getApprovalUser(nodeRoleList));
                break;
            case ApprovalConstant.APPROVAL_DEP_OWNER_SPECIFIC:
                // 指定部门负责人
                nodeRoleList.stream().filter(nodeRole -> SystemEntityCodes.DEPARTMENT_CODE == nodeRole.getId().getEntityCode()).forEach(nodeRole -> {
                    addDeptOwnerUser(nodeRole.getId(), approveUserIds);
                });
                break;

            case ApprovalConstant.APPROVAL_DEP_OWNER_INITIATOR:
                // 发起人部门负责人
                ID departmentOwnerUser = initiatorDepartmentByLevel(entityRecord.id(), deptLevel);
                if (departmentOwnerUser != null) {
                    approveUserIds.add(departmentOwnerUser);
                }
                break;

            case ApprovalConstant.APPROVAL_DEP_OWNER_DATA:
                // 数据所属部门负责人
                ID ownerDepartment = entityRecord.getFieldValue(CommonFields.ownerDepartment);
                ID dataOwnerUser = findDeptLevelOwnerUser(ownerDepartment, deptLevel);
                if (dataOwnerUser != null) {
                    approveUserIds.add(dataOwnerUser);
                }
                break;

            default:
                // 其他情况，可以添加特定的处理逻辑
                break;
        }
        //处理自选审批人逻辑,之前的逻辑是将自选审批人放在nodeRoleList中了
        approveUserIds.addAll(getApprovalUser(nodeRoleList.stream().filter(nodeRole -> SystemEntityCodes.USER_CODE == nodeRole.getId().getEntityCode()).collect(Collectors.toList())));

        return approveUserIds.stream().filter(userId -> userId != null && userService.getUserById(userId) != null).distinct().collect(Collectors.toList());
    }

    /**
     * 发起人
     */
    public ID initiatorDepartmentByLevel(ID recordId, int deptLevel) {
        //审核中的实体ID
        EntityRecord taskRecord = queryOneRecord(SystemEntities.ApprovalTask, String.format(" [entityId] = '%s'",recordId), null, DATE_DESC_STR);
        ID recordUserId;
        if (taskRecord != null) {
            String wfProcInsId = taskRecord.getFieldValue("wfProcInsId");
            ApprovalTask firstTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, String.format(" wfProcInsId = '%s'",wfProcInsId), null, " createdOn asc");
            recordUserId = firstTask.getCreatedBy();
        } else {
            // 如果没有审核中的任务，则是刚发起的流程，拿当前登录用户
            recordUserId = callerContext.getCallerID();
        }
        return userService.getDeptOwnerUserByLevel(recordUserId, deptLevel);
    }

    /**
     * 添加层级部门负责人
     */
    public ID findDeptLevelOwnerUser(ID ownerDepartment, int deptLevel) {
        return userService.getDeptOwnerUserByLevel(ownerDepartment, deptLevel);

    }

    /**
     * 添加部门负责人
     */
    private void addDeptOwnerUser(ID ownerDepartment, List<ID> approveUserIds) {
        //查找部门负责人
        ID departmentOwnerUser = userService.getDepartmentOwnerUser(ownerDepartment);
        if (departmentOwnerUser != null) {
            approveUserIds.add(departmentOwnerUser);
        }
    }

    /**
     * 若无指定ID，获取最新流程配置
     *
     * @param approvalConfigId 配置ID
     * @param entityId         实体ID
     * @return
     */
    public ApprovalConfig getLastApprovalConfig(ID approvalConfigId, ID entityId) {
        //若无指定ID，直接查最新的
        if (approvalConfigId == null) {
            String filter = String.format("[entityCode] = '%s' AND isDisabled = 0  AND  approvalFlowId is not null ", entityId.getEntityCode());
            return super.queryOneCustomPojo(ApprovalConfig.class, SystemEntities.ApprovalConfig, filter, null, " [modifiedOn] DESC ");
        }
        //指定ID
        return super.queryOneCustomPojoById(ApprovalConfig.class, approvalConfigId);
    }

    /**
     * 修改实体流程字段信息
     */
    public void updateEntityApprovalInfo(ID entityId, ID approvalConfigId, Integer approvalStatus, String remark) {
        Entity entity = pm.getMetadataManager().getEntity(entityId.getEntityCode());
        // 获取记录对象
        EntityRecord entityRecord = super.newRecord(entityId.getEntityCode());
        entityRecord.setFieldValue(entity.getIdField().getName(), entityId);
        ID callerId = ID.valueOf(callerContext.getCallerId());
        if (approvalConfigId != null && entity.containsField(CommonFields.approvalConfigId)) {
            entityRecord.setFieldValue(CommonFields.approvalConfigId, approvalConfigId);
        }
        if (entity.containsField(CommonFields.approvalStatus)) {
            entityRecord.setFieldValue(CommonFields.approvalStatus, approvalStatus);
        }
        if (entity.containsField(CommonFields.lastApprovedBy)) {
            entityRecord.setFieldValue(CommonFields.lastApprovedBy, callerId);
        }
        if (entity.containsField(CommonFields.lastApprovedOn)) {
            entityRecord.setFieldValue(CommonFields.lastApprovedOn, new java.util.Date());
        }
        if (entity.containsField(CommonFields.lastApprovalRemark)) {
            entityRecord.setFieldValue(CommonFields.lastApprovalRemark, remark);
        }
        pm.update(entityRecord);
    }

    /**
     * 获取流程定义对象
     *
     * @param configId ID
     * @return
     */
    public ApprovalFlowNodeVO getFlowDefinitionByConfigId(String configId) {
        ApprovalFlowNodeVO approvalFlowNodeVO = new ApprovalFlowNodeVO();
        ApprovalConfig approvalConfig = super.queryOneCustomPojoById(ApprovalConfig.class, ID.valueOf(configId));
        AssertHelper.isNotNull(approvalConfig, "未找到对应的流程配置id=" + configId);
        approvalFlowNodeVO.setFlowName(approvalConfig.getFlowName());
        approvalFlowNodeVO.setApprovalConfigId(approvalConfig.getApprovalConfigId().toString());
        //获取最新的流程定义
        if (approvalConfig.getApprovalFlowId() != null) {
            ApprovalFlow approvalFlow = super.queryOneCustomPojoById(ApprovalFlow.class, approvalConfig.getApprovalFlowId());
            FlowRootNode flowRootNode = JsonHelper.readJsonValue(approvalFlow.getFlowDefinition(), new TypeReference<FlowRootNode>() {
            });
            approvalFlowNodeVO.setNodeConfig(flowRootNode.getNodeConfig());
        }
        return approvalFlowNodeVO;
    }

    /**
     * 保存最新的工作流
     *
     * @param flowRootNode 流程定义对象
     */
    @Transactional(propagation = Propagation.NESTED)
    public void saveLastApprovalFlow(FlowRootNode flowRootNode) {
        //流程配置ID
        String approvalConfigId = flowRootNode.getApprovalConfigId();
        //流程定义Json
        String flowDefinition = JsonHelper.writeObjectAsString(flowRootNode);
        EntityRecord configRecord = super.queryRecordById(ID.valueOf(approvalConfigId));
        AssertHelper.isNotNull(configRecord, "未找到对应的流程配置id=" + approvalConfigId);
        ID oldApprovalFlowId = configRecord.getFieldValue(ApprovalConstant.APPROVAL_FLOW_ID_KEY);
        //是否有流程
        if (ObjectUtils.isNotEmpty(oldApprovalFlowId)) {
            EntityRecord flowRecord = super.queryRecordById(oldApprovalFlowId);
            AssertHelper.isNotNull(flowRecord, "未找到对应的流程定义id=" + oldApprovalFlowId);
            String oldFlowDefinition = flowRecord.getFieldValue(ApprovalConstant.APPROVAL_FLOW_DEFINITION_KEY);
            //判断流程定义json是否改动
            if (oldFlowDefinition == null || oldFlowDefinition.equals(flowDefinition)) {
                return;
            }
        }
        //保存新的流程
        String approvalFlowId = saveApprovalFlow(approvalConfigId, flowDefinition);
        //更新流程配置
        updateApprovalConfig(configRecord, approvalFlowId);
    }


    /**
     * 获取审核用户
     *
     * @param nodeRoleList
     * @return
     */
    public List<ID> getApprovalUser(List<NodeRole> nodeRoleList) {
        if (CollectionUtils.isEmpty(nodeRoleList)) {
            return Collections.emptyList();
        }
        Set<ID> userIds = new HashSet<>();
        for (NodeRole nodeRole : nodeRoleList) {
            int entityCode = nodeRole.getId().getEntityCode();
            //角色、部门、团队
            if (SystemEntityCodes.USER_CODE != entityCode) {
                userIds.addAll(userService.getUserListById(nodeRole.getId()));
            } else {
                userIds.add(nodeRole.getId());
            }
        }
        return new ArrayList<>(userIds);
    }

    /**
     * 添加任务节点
     */
    public void addTaskChildNodes(List<TaskChildNode> taskChildNodeList, EntityRecord entityRecord, ChildNode childNode) {
        if (childNode == null) {
            return;
        }
        // 条件节点
        if (childNode.getType() == ApprovalConstant.APPROVAL_TYPE_ROUTE) {
            List<ConditionNodes> conditionNodes = childNode.getConditionNodes();
            //符合条件的节点
            ConditionNodes eligibleConditionNode = findEligibleConditionNode(conditionNodes, entityRecord);
            if (eligibleConditionNode != null) {
                addTaskChildNodes(taskChildNodeList, entityRecord, eligibleConditionNode.getChildNode());
            } else {
                // 走兜底操作
                addTaskChildNodes(taskChildNodeList, entityRecord, conditionNodes.get(conditionNodes.size() - 1).getChildNode());
            }
        } else {
            TaskChildNode taskChildNode = new TaskChildNode();
            BeanUtils.copyProperties(childNode, taskChildNode);
            taskChildNodeList.add(taskChildNode);
        }
        addTaskChildNodes(taskChildNodeList, entityRecord, childNode.getChildNode());
    }

    /**
     * 查找符合条件的节点
     */
    private ConditionNodes findEligibleConditionNode(List<ConditionNodes> conditionNodes, EntityRecord entityRecord) {
        String entityIdFieldName = entityRecord.getEntity().getIdField().getName();
        String entityName = entityRecord.getEntity().getName();
        for (ConditionNodes conditionNode : conditionNodes) {
            QuerySchema querySchema = new QuerySchema();
            querySchema.setSelectFields(entityIdFieldName);
            querySchema.setMainEntity(entityName);
            String filter = FilterHelper.toFilter(conditionNode.getFilter());
            String filterStr = StrUtil.isNotBlank(filter) ? filter : "1=1";

            String formattedFilter = String.format(" ( %s ) AND [%s] = '%s'", filterStr,entityIdFieldName, entityRecord.id());

            querySchema.setFilter(formattedFilter);
            List<Map<String, Object>> resultList = super.queryListMap(querySchema, new Pagination(1, 1));
            if (!resultList.isEmpty()) {
                return conditionNode;
            }
        }
        if(!conditionNodes.isEmpty()){
            return conditionNodes.get(conditionNodes.size()-1);
        }
        return null;
    }

    /**
     * 统计流程配置状态数
     *
     * @param approvalConfigId 配置ID
     */
    private void statisticsConfigStateTotal(String approvalConfigId) {
        Map<String, Object> dataMap = new HashMap<>();
        String filter = "[approvalConfigId] = '%s' AND [approvalStatus]= %d";
        Pagination pagination = new Pagination(1, 1);
        //已完成的流程统计
        super.queryListRecord(SystemEntities.ApprovalTask, String.format(filter, approvalConfigId, ApprovalConstant.APPROVAL_STATUS_COMPLETED), null, null, pagination);
        dataMap.put("completeTotal", pagination.getTotal());
        //正在运行的流程统计
        super.queryListRecord(SystemEntities.ApprovalTask, String.format(filter, approvalConfigId, ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW), null, null, pagination);
        dataMap.put("runningTotal", pagination.getTotal());
        super.saveOrUpdateRecord(SystemEntities.ApprovalConfig, ID.valueOf(approvalConfigId), dataMap);
    }

    /**
     * 保存流程历史记录（默认当前登录人）
     *
     * @param approvalTask
     */
    public void saveApprovalHistory(ApprovalTask approvalTask, String oldStepName, String signatureImage, Integer nodeType, boolean isBacked, ID[] currentCCTo) {
        ApprovalHistory approvalHistory = createApprovalHistory(approvalTask, oldStepName, nodeType, isBacked, currentCCTo, ID.valueOf(callerContext.getCallerId()));
        approvalHistory.setSignatureImage(signatureImage);
        super.saveOrUpdateRecord(SystemEntities.ApprovalHistory, null, approvalHistory);
    }

    /**
     * 保存流程历史记录指定审核人（为null是系统操作）
     */
    public void saveApprovalHistory(ApprovalTask approvalTask, String oldStepName, Integer nodeType, boolean isBacked, ID[] currentCCTo, ID approver) {
        ApprovalHistory approvalHistory = createApprovalHistory(approvalTask, oldStepName, nodeType, isBacked, currentCCTo, approver);
        super.saveOrUpdateRecord(SystemEntities.ApprovalHistory, null, approvalHistory);
    }

    private static ApprovalHistory createApprovalHistory(ApprovalTask approvalTask, String oldStepName, Integer nodeType, boolean isBacked, ID[] currentCCTo, ID approver) {
        ApprovalHistory approvalHistory = new ApprovalHistory();
        BeanUtils.copyProperties(approvalTask, approvalHistory);
        approvalHistory.setApprover(approver);
        approvalHistory.setStepName(oldStepName);
        approvalHistory.setNodeType(nodeType);
        approvalHistory.setIsBacked(isBacked);
        approvalHistory.setCurrentCCTo(currentCCTo);
        return approvalHistory;
    }

    /**
     * 判断实体流程是否存在
     *
     * @param entityId
     */
    private void isExistApproval(ID entityId) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put(ApprovalConstant.APPROVAL_ENTITY_ID_KEY, entityId.toString());
        String filter = String.format("[entityId] = :entityId  AND ([approvalStatus]=%d OR [approvalStatus]=%d ) ", ApprovalConstant.APPROVAL_STATUS_UNDER_REVIEW, ApprovalConstant.APPROVAL_STATUS_COMPLETED);
        List<EntityRecord> entityRecordList = super.queryListRecord(SystemEntities.ApprovalTask, filter, paramMap, null, null);
        AssertHelper.isEmpty(entityRecordList, "流程已经审核完成或者正在审批中...");
    }

    /**
     * 判断是否有提交审核权限
     *
     * @param nodeRoleType 审批类型
     * @param nodeRoleList 指定用户
     * @param entityRecord 实体数据
     * @return
     */
    private boolean isSubmitApprovalPermissions(int nodeRoleType, List<NodeRole> nodeRoleList, EntityRecord entityRecord, int deptLevel) {
        ID callerId = ID.valueOf(callerContext.getCallerId());
        ID recordUserId = null;
        if(entityRecord.getEntity().containsField(CommonFields.ownerUser)){
            recordUserId = entityRecord.getFieldValue(CommonFields.ownerUser);
        }
        switch (nodeRoleType) {
            case ApprovalConstant.APPROVAL_USER_ALL:
                // 所有人都可提交审核
                return true;
            case ApprovalConstant.APPROVAL_USER_SELF:
                // 记录所属用户
                return recordUserId != null && callerId.equals(recordUserId);
            case ApprovalConstant.APPROVAL_USER_APPOINT:
                // 指定用户可以提交审核
                return getApprovalUser(nodeRoleList).contains(callerId);
            case ApprovalConstant.APPROVAL_DEP_OWNER_SPECIFIC:
                // 指定部门负责人
                for (NodeRole nodeRole : nodeRoleList) {
                    ID departmentOwnerUser = userService.getDepartmentOwnerUser(nodeRole.getId());
                    if (departmentOwnerUser != null && callerId.equals(departmentOwnerUser)) {
                        return true;
                    }
                }
                // 指定部门负责人都不符合，则返回false
                return false;

            case ApprovalConstant.APPROVAL_DEP_OWNER_INITIATOR:
                //发起人部门负责人
                return callerId.equals(initiatorDepartmentByLevel(entityRecord.id(), deptLevel));

            case ApprovalConstant.APPROVAL_DEP_OWNER_DATA:
                //数据所属部门负责人
                ID ownerDepartment = entityRecord.getFieldValue(CommonFields.ownerDepartment);
                return callerId.equals(findDeptLevelOwnerUser(ownerDepartment, deptLevel));

            default:
                return false;
        }
    }

    /**
     * 保存审批流程
     *
     * @param approvalConfigId 配置ID
     * @param flowDefinition   流程定义json
     * @return 流程ID
     */
    private String saveApprovalFlow(String approvalConfigId, String flowDefinition) {
        ApprovalFlow approvalFlow = new ApprovalFlow();
        approvalFlow.setApprovalConfigId(ID.valueOf(approvalConfigId));
        approvalFlow.setFlowDefinition(flowDefinition);
        return super.saveOrUpdateRecord(SystemEntities.ApprovalFlow, null, approvalFlow).toString();
    }

    /**
     * 更新审批配置
     *
     * @param configRecord   老配置数据
     * @param approvalFlowId 流程节点ID
     */
    public void updateApprovalConfig(EntityRecord configRecord, String approvalFlowId) {
        Integer entityCode = configRecord.getFieldValue(ApprovalConstant.APPROVAL_ENTITY_CODE_KEY);
        String flowName = configRecord.getFieldValue("flowName");
        ApprovalConfig approvalConfig = new ApprovalConfig();
        approvalConfig.setApprovalFlowId(ID.valueOf(approvalFlowId));
        approvalConfig.setEntityCode(entityCode);
        approvalConfig.setFlowName(flowName);
        approvalConfig.setIsDisabled(false);
        super.saveOrUpdateRecord(SystemEntities.ApprovalConfig, configRecord.id(), approvalConfig);

        Entity entity = pm.getMetadataManager().getEntity(entityCode);

        createApprovalSystemFields(entity.getName());
    }

    /**
     * 更新审批任务
     *
     * @param approvalTask       流程任务
     * @param taskChildNodeList  流程节点对象集合
     * @param approvalProcessDTO 流程评论对象
     */
    @Transactional
    public void processApprovalTask(ApprovalTask approvalTask, List<TaskChildNode> taskChildNodeList, ApprovalProcessDTO approvalProcessDTO, boolean systemOperation) {
        approvalTask.setRemark(approvalProcessDTO.getRemark());
        approvalTask.setApprovalOn(new Date());
        approvalTask.setApprovalUser(ID.valueOf(callerContext.getCallerId()));
        //流程拓展任务
        addAttrTask(approvalTask, approvalProcessDTO, taskChildNodeList);
        List<ID> currentCCToUserList = getApprovalUser(approvalProcessDTO.getCurrentCCToUserList());
        ID[] currentCCtoUserArray = null;
        if (!CollectionUtils.isEmpty(currentCCToUserList)) {
            currentCCtoUserArray = currentCCToUserList.toArray(new ID[0]);
        }
        //历史审核节点类型
        int historyNodeType = ApprovalConstant.APPROVAL_TYPE_APPROVE;
        if (approvalProcessDTO.getIsBacked()) {
            historyNodeType = ApprovalConstant.APPROVAL_TYPE_APPROVE_REJECTED;
        }
        //流程审核历史
        if (systemOperation) {
            saveApprovalHistory(approvalTask, approvalTask.getStepName(), historyNodeType, approvalProcessDTO.getIsBacked(), null, null);
        } else {
            saveApprovalHistory(approvalTask, approvalTask.getStepName(), approvalProcessDTO.getSignatureImage(), historyNodeType, approvalProcessDTO.getIsBacked(), currentCCtoUserArray);
        }

        //是否驳回
        if (approvalProcessDTO.getIsBacked()) {
            approvalTask.setStepName("流程已驳回");
            approvalTask.setCurrentNode(-1);
            approvalTask.setApprover(new ID[0]);
            approvalTask.setApprovalStatus(ApprovalConstant.APPROVAL_STATUS_REJECTED);
            //驳回通知
            notificationService.addApprovalNotification(approvalTask.getEntityId(), MessageEnum.APPROVAL_MSG_REJECTED, approvalTask.getCreatedBy());
            //同步更新关联数据的审批状态
            updateCascadeApprovalStatus(approvalTask.getEntityId(),approvalTask.getApprovalFlowId(),approvalTask.getApprovalStatus());
        } else {
            boolean turnNext = true;
            if(approvalTask.getCurrentNode() >= 0){
                TaskChildNode taskChildNode = taskChildNodeList.get(approvalTask.getCurrentNode());
                // 获取记录对象
                EntityRecord entityRecord = super.queryRecordById(approvalTask.getEntityId());
                //如果当前任务审核人中无当前用户（转审、加签导致），需要校验审核
                if (approvalTask.getApprover().length != 0 && !containsApprover(approvalTask.getEntityId())) {
                    //校验是否有权限审核
                    AssertHelper.isTrue(isSubmitApprovalPermissions(taskChildNode.getNodeRoleType(), taskChildNode.getNodeRoleList(), entityRecord, taskChildNode.getDeptLevel()), "您无权提交审核！");
                }
                //会签（校验）
                if (approvalTask.getSignType() == ApprovalConstant.APPROVAL_COUNTER_SIGN) {
                    turnNext = counterSignFinish(approvalTask);
                }
                //流程流转
                if (turnNext) {
                    ApprovalHelper.doStrategy(approvalTask, taskChildNodeList, approvalProcessDTO);
                }
            }
            if (approvalTask.getApprovalStatus() == ApprovalConstant.APPROVAL_STATUS_COMPLETED) {
                //同步更新关联数据的审批状态
                updateCascadeApprovalStatus(approvalTask.getEntityId(),approvalTask.getApprovalFlowId(),approvalTask.getApprovalStatus());
            }
        }
        //修改实体审核信息
        updateEntityApprovalInfo(approvalTask.getEntityId(), null, approvalTask.getApprovalStatus(), approvalProcessDTO.getRemark());
        //修改流程任务实体信息
        super.saveOrUpdateRecord(SystemEntities.ApprovalTask, approvalTask.getApprovalTaskId(), approvalTask);
        //实体类流转历史记录
        revisionHistoryService.insertApprovalHistory(approvalTask.getEntityId(), approvalProcessDTO.getIsBacked());

        //执行抄送逻辑
        if (currentCCtoUserArray != null) {
            notificationService.addApprovalNotification(currentCCtoUserArray, approvalTask.getEntityId(), MessageEnum.APPROVAL_MSG_SEND);
        }

        //执行触发器逻辑
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null) {
            if (approvalProcessDTO.getIsBacked()) {
                triggerService.executeTrigger(TriggerWhenEnum.REJECTED, approvalTask.getEntityId(), triggerService.getTriggerLock());
            }else if(approvalTask.getApprovalStatus() == ApprovalConstant.APPROVAL_STATUS_COMPLETED){
                triggerService.executeTrigger(TriggerWhenEnum.APPROVED, approvalTask.getEntityId(), triggerService.getTriggerLock());
            }
        }

    }

    /**
     * 审批过程中添加额外操作
     *
     * @return
     */
    private void addAttrTask(ApprovalTask approvalTask, ApprovalProcessDTO approvalProcessDTO, List<TaskChildNode> taskChildNodeList) {
        // 添加抄送人
        addCcToUser(approvalTask, approvalProcessDTO);
        // 添加下个节点的审批人
        addNextApprovalUser(approvalTask, approvalProcessDTO, taskChildNodeList);
        String nodeListStr = JsonHelper.writeObjectAsString(taskChildNodeList);
        approvalTask.setAttrMore(nodeListStr);
    }

    /**
     * 流程任务添加抄送人
     */
    private void addCcToUser(ApprovalTask approvalTask, ApprovalProcessDTO approvalProcessDTO) {
        //当前新增抄送人
        List<NodeRole> currentCCToUserList = approvalProcessDTO.getCurrentCCToUserList();
        if (CollectionUtils.isEmpty(currentCCToUserList)) {
            return;
        }
        List<ID> cctoUser = getApprovalUser(currentCCToUserList);
        //原流程任务的抄送人
        ID[] ccTo = approvalTask.getCcTo();
        if (ccTo == null) {
            ccTo = new ID[0];
        }
        Set<ID> newCCtoUsers = new HashSet<>(Arrays.asList(ccTo));
        newCCtoUsers.addAll(cctoUser);
        approvalTask.setCcTo(newCCtoUsers.toArray(new ID[0]));
    }

    /**
     * 下个节点添加审批人
     */
    private void addNextApprovalUser(ApprovalTask approvalTask, ApprovalProcessDTO approvalProcessDTO, List<TaskChildNode> taskChildNodeList) {
        List<NodeRole> nextApprovalUserList = approvalProcessDTO.getNextApprovalUserList();
        if (CollectionUtils.isEmpty(nextApprovalUserList) || approvalTask.getCurrentNode() == ApprovalConstant.APPROVAL_TYPE_END || approvalProcessDTO.getIsBacked()) {
            return;
        }
        //下个节点
        int nextNode = approvalTask.getCurrentNode() + 1;
        for (int i = nextNode; i < taskChildNodeList.size(); i++) {
            TaskChildNode taskChildNode = taskChildNodeList.get(nextNode);
            //找到下个审核节点
            if (taskChildNode.getType() == ApprovalConstant.APPROVAL_TYPE_APPROVE) {
                List<NodeRole> nodeRoleList = taskChildNode.getNodeRoleList();
                nodeRoleList.addAll(nextApprovalUserList);
                return;
            }
        }
    }

    /**
     * 会签是否所有人审核完成
     *
     * @return
     */
    private boolean counterSignFinish(ApprovalTask approvalTask) {
        // 获取调用者ID
        ID callerId = ID.valueOf(callerContext.getCallerId());
        // 获取审核人数组，并过滤掉调用者ID
        ID[] approveIds = Arrays.stream(approvalTask.getApprover()).filter(id -> !id.equals(callerId)).toArray(ID[]::new);
        approvalTask.setApprover(approveIds);
        // 判断审核人数组是否为空
        return approveIds.length == 0;
    }

    /**
     * 历史审核详情节点
     */
    private void addApprovalHistorySteps(List<ApprovalStepsVO> approvalStepsVOList, List<TaskChildNode> taskChildNodes, List<ApprovalHistory> historyList) {
        for (ApprovalHistory history : historyList) {
            Integer currentNode = history.getCurrentNode();
            ApprovalStepsVO hisStep = new ApprovalStepsVO();
            BeanUtils.copyProperties(history, hisStep);
            //审核中的节点
            if (currentNode >= 0) {
                TaskChildNode taskChildNode = taskChildNodes.get(currentNode);
                if (ApprovalConstant.APPROVAL_TYPE_SEND == taskChildNode.getType()) {
                    continue;
                }
                hisStep.setSignType(taskChildNode.getMultiPersonApproval());
            }
            hisStep.setRecordId(history.getApprovalTaskId());
            String stepUserName;
            if (ObjectUtil.isNull(history.getApprover())) {
                stepUserName = ApprovalConstant.APPROVAL_STR_SKIP;
            } else {
                stepUserName = userService.getUserName(history.getApprover());
            }
            hisStep.setStepUserName(stepUserName);
            hisStep.setState(history.getNodeType());
            hisStep.setIsBacked(history.getIsBacked());
            hisStep.setCreatedOn(history.getApprovalOn());
            approvalStepsVOList.add(hisStep);
        }
    }

    /**
     * 当前任务步骤
     *
     * @return
     */
    private ApprovalStepsVO createApprovalStepForOngoing(TaskChildNode taskChildNode, ApprovalTask approvalTask, ID id) {
        ApprovalStepsVO stepVO = new ApprovalStepsVO();
        stepVO.setRecordId(approvalTask.getApprovalTaskId());
        stepVO.setStepName(taskChildNode.getNodeName());
        stepVO.setApprovalTaskId(approvalTask.getApprovalTaskId());
        stepVO.setCurrentNode(approvalTask.getCurrentNode());
        stepVO.setStepUserName(userService.getUserName(id));
        stepVO.setStepUserList(Arrays.stream(approvalTask.getApprover()).map(userId -> pm.getQueryCache().getIDName(userId.getId())).collect(Collectors.toList()));
        stepVO.setSignType(taskChildNode.getMultiPersonApproval());
        stepVO.setCreatedOn(approvalTask.getApprovalOn());
        stepVO.setState(ApprovalConstant.APPROVAL_STATUS_PENDING);
        //转审
        List<ID> referralUserList = getApprovalUser(taskChildNode.getReferralUserList());
        if (referralUserList.contains(id)) {
            stepVO.setOperationState(ApprovalConstant.APPROVAL_OPERATION_REFERRAL);
        }
        //加签
        List<ID> signUserList = getApprovalUser(taskChildNode.getSignUserList());
        if (signUserList.contains(id)) {
            stepVO.setOperationState(ApprovalConstant.APPROVAL_OPERATION_SIGN);
        }
        return stepVO;
    }

    /**
     * 存储启动流程节点记录
     */
    private void addStartSteps(List<ApprovalStepsVO> approvalStepsVOList, ApprovalTask approvalTask) {
        ApprovalStepsVO startStep = new ApprovalStepsVO();
        if (approvalTask.getApprovalConfigId() == null) {
            startStep.setStepName(ApprovalConstant.APPROVAL_STR_AUTO);
            startStep.setStepUserName(ApprovalConstant.APPROVAL_STR_AUTO);
        } else {
            startStep.setRecordId(approvalTask.getApprovalConfigId());
            startStep.setStepUserName(userService.getUserName(approvalTask.getCreatedBy()));
            IDName configIdName = pm.getQueryCache().getIDName(approvalTask.getApprovalConfigId().getId());
            startStep.setStepName(configIdName.getName());
            startStep.setFlowType(StrUtil.isNotBlank(approvalTask.getWfProcInsId()) ? ApprovalConstant.APPROVAL_OR_SIGN : ApprovalConstant.APPROVAL_COUNTER_SIGN);
        }
        startStep.setNodeType(ApprovalConstant.APPROVAL_TYPE_START);
        startStep.setCreatedOn(approvalTask.getCreatedOn());
        approvalStepsVOList.add(startStep);
    }

    public Map<String,Object> getHisActivityIns(ID entityId) {
        String filter = String.format(" [entityId] = :entityId ");
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("entityId", entityId);

        ApprovalTask approvalTask = super.queryOneCustomPojo(ApprovalTask.class, SystemEntities.ApprovalTask, filter, paramMap, DATE_DESC_STR);
        AssertHelper.isNotNull(approvalTask, "未找到对应的流程记录");
        //判断是否是复杂工作流
        String wfProcInsIdId = approvalTask.getWfProcInsId();
        if (!StrUtil.isNotBlank(wfProcInsIdId)) {
            throw new ServiceException("复杂工作流获取失败！");
        }
        ID approvalFlowId = approvalTask.getApprovalFlowId();
        if (approvalFlowId == null) {
            throw new ServiceException("复杂工作流流程定义获取失败！");
        }
        MetaWorkFlowService metaWfService = pluginService.getMetaWfService();
        FlowRelatedService metaRelatedService = pluginService.getMetaRelatedService();
        if (metaWfService == null || metaRelatedService == null) {
            throw new ServiceException("复杂工作流插件读取失败！");
        }
        List<HisActivityInsVO> historicActivityInstancesList = metaWfService.getHistoricActivityInstancesList(wfProcInsIdId);

        String bpmnXmlStr = metaRelatedService.getBpmnXmlStrByFlowId(approvalFlowId);

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("hisActivityInsList",historicActivityInstancesList);
        resultMap.put("bpmnXmlStr",bpmnXmlStr);
        return resultMap;
    }


    /**
     * 同步更新关联数据的审批状态
     * @param recordId 数据ID
     * @param approvalFlowId 流程定义ID
     * @param approvalStatus 审批状态
     */
    public void updateCascadeApprovalStatus(ID recordId,ID approvalFlowId,int approvalStatus){
        //同步审核状态
        EntityRecord approvalFlow = super.queryRecordById(approvalFlowId,"flowDefinition");
        FlowRootNode flowRootNode = JsonHelper.readJsonValue(approvalFlow.getFieldValue("flowDefinition"), new TypeReference<FlowRootNode>() {
        });
        if (flowRootNode == null) {
            return;
        }
        NodeConfig startNodeConfig = flowRootNode.getNodeConfig();
        if (startNodeConfig != null && startNodeConfig.getCascades() != null && !startNodeConfig.getCascades().isEmpty()) {
            List<EntityRecord> entityRecords = crudService.queryCascadeRecordList(recordId, startNodeConfig.getCascades());
            for (EntityRecord entityRecord : entityRecords) {
                updateEntityApprovalInfo(entityRecord.id(), null, approvalStatus, "同步审批状态");

                //审批状态同步时触发相关审批触发器（提交审批暂时不触发相关触发器）
                TriggerService triggerService = pluginService.getTriggerService();
                if (triggerService != null) {
                    if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_COMPLETED) {
                        triggerService.executeTrigger(TriggerWhenEnum.APPROVED, entityRecord.id(), triggerService.getTriggerLock());
                    } else if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_REJECTED ) {
                        triggerService.executeTrigger(TriggerWhenEnum.REJECTED, entityRecord.id(), triggerService.getTriggerLock());
                    } else if (approvalStatus == ApprovalConstant.APPROVAL_STATUS_REVOCATION) {
                        triggerService.executeTrigger(TriggerWhenEnum.REVOKED, entityRecord.id(), triggerService.getTriggerLock());
                    }
                }
            }
        }
    }


    /**
     * 手动开启审批相关字段
     * @param entityName
     */
    public void createApprovalSystemFields(String entityName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        //判断是否已经存在审核字段
        if (!entity.containsField(CommonFields.approvalConfigId)) {
            entityManagerService.createApprovalSystemFields(entity.getEntityCode());
        }
    }


    /**
     * 获取审批完成依然可以修改的实体
     * @return
     */
    public List<String> getModifiableEntityList(){
        if(APPROVAL_MODIFIABLE_ENTITY == null){
            APPROVAL_MODIFIABLE_ENTITY = new ArrayList<>();
            String approvalModifiableEntity = systemSetting.getApprovalModifiableEntity();
            if(StringUtils.isNotBlank(approvalModifiableEntity)){
                APPROVAL_MODIFIABLE_ENTITY.addAll(Arrays.asList(approvalModifiableEntity.split(",")));
            }
        }
        return APPROVAL_MODIFIABLE_ENTITY;
    }

    /**
     * 撤回审批中的流程（基础工作流）
     * 只有发起人能撤回
     *
     * @param approvalTaskId
     */
    @Transactional
    public void withdraw(ID approvalTaskId) {
        ApprovalTask approvalTask = queryOneCustomPojoById(ApprovalTask.class, approvalTaskId);
        if(!approvalTask.getCreatedBy().equals(callerContext.getCallerID())){
            throw new ServiceException("当前登录用户权限不足！");
        }
        approvalTask.setStepName("流程已撤销");
        approvalTask.setCurrentNode(-1);
        approvalTask.setApprover(new ID[0]);
        approvalTask.setApprovalStatus(ApprovalConstant.APPROVAL_STATUS_REVOCATION);
        //同步更新关联数据的审批状态
        updateCascadeApprovalStatus(approvalTask.getEntityId(),approvalTask.getApprovalFlowId(),approvalTask.getApprovalStatus());
        //修改流程任务实体信息
        super.saveOrUpdateRecord(SystemEntities.ApprovalTask, approvalTask.getApprovalTaskId(), approvalTask);

        EntityRecord record = super.newRecord(approvalTask.getEntityId().getEntityCode());
        record.setFieldValue(record.getEntity().getIdField().getName(),approvalTask.getEntityId());
        record.setFieldValue(CommonFields.approvalStatus,ApprovalConstant.APPROVAL_STATUS_REVOCATION);
        record.setFieldValue(CommonFields.lastApprovedBy,callerContext.getCallerID());
        record.setFieldValue(CommonFields.lastApprovedOn,new Date());
        record.setFieldValue(CommonFields.lastApprovalRemark,"审批流程已撤销");
        super.updateRecord(record);
        //撤回触发器
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null) {
            triggerService.executeTrigger(TriggerWhenEnum.REJECTED, approvalTask.getEntityId(), triggerService.getTriggerLock());
        }
    }

    public List<Map<String, Object>> queryApprovalTask(int type, QuerySchema querySchema, Pagination pagination) {
        List<Map<String, Object>> maps = super.queryListMap(querySchema, pagination);
        //查询结果处理
        if(type == 2){
            maps.forEach(map -> {
                IDName idName = (IDName) map.get("entityId");
                if(idName == null){
                    return;
                }
                Map<String, Object> recordMap = super.queryMapById(idName.getId());
                if(recordMap == null){
                    map.put("approvalStatus",null);
                    map.put("approvalOn",null);
                    map.put("approvalUser",null);
                }else{
                    map.put("approvalStatus",recordMap.get(CommonFields.approvalStatus));
                    map.put("remark",recordMap.get(CommonFields.lastApprovalRemark));
                    map.put("approvalOn",recordMap.get(CommonFields.lastApprovedOn));
                }
            });
        }
        return maps;
    }
}
