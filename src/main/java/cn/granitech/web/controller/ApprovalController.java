package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.ApprovalService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.approval.StartApproval;
import cn.granitech.web.pojo.approval.dto.ApprovalProcessDTO;
import cn.granitech.web.pojo.approval.dto.ApprovalTaskOperationDTO;
import cn.granitech.web.pojo.approval.node.FlowRootNode;
import cn.granitech.web.pojo.approval.node.TaskChildNode;
import cn.granitech.web.pojo.approval.vo.*;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 审核流程
 *
 * @author Kan XiangGui
 * @date 2023-06-27
 * @Description
 */

@RestController
@RequestMapping("/approval")
public class ApprovalController {

    @Resource
    ApprovalService approvalService;



    /**
     * 任务查询
     */
    @RequestMapping("/queryApprovalTask")
    public ResponseBean<ListQueryResult> getApprovalTask(@RequestParam(name = "type") int type,
                                                                   @RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.ApprovalTask);
        QuerySchema querySchema = requestBody.querySchema();
        Pagination pagination = requestBody.pagination();
        ListQueryResult queryResult = new ListQueryResult();
        List<Map<String, Object>> resultList = approvalService.queryApprovalTask(type,querySchema, pagination);
        queryResult.setDataList(resultList);
        queryResult.setPagination(pagination);
        return new ResponseBean<>(200, null, "success", queryResult);
    }


    /**
     * 审批中心去重实体
     *
     * @param type 1.待我审核 2.我提交的 3.抄送我的
     * @return
     */
    @RequestMapping("/getEntityApprovalTaskList")
    public ResponseBean<List<Map<String, Object>>> getEntityApprovalTaskList(@RequestParam(name = "type") int type) {
        return ResponseHelper.ok(approvalService.getEntityApprovalTaskList(type));
    }



    /**
     * 获取实体类可用的流程配置
     *
     * @param recordId 记录Id
     * @return
     */
    @RequestMapping("/getEntityApprovalConfigList")
    public ResponseBean getEntityApprovalConfigList(@RequestParam(name = "recordId") ID recordId) {
        return ResponseHelper.ok(approvalService.getEntityApprovalConfigList(recordId));
    }

    /**
     * 获取实体的流程配置
     *
     * @param entityName
     * @return
     */
    @RequestMapping("/getApprovalConfigByEntity")
    public ResponseBean getApprovalConfigByEntity(String entityName) {
        return ResponseHelper.ok(approvalService.getApprovalConfigByEntity(entityName));
    }


    /**
     * 获取当前记录审核状态
     *
     * @param recordId 记录Id
     * @return
     */
    @RequestMapping("/recordApprovalState")
    public ResponseBean recordApprovalState(@RequestParam(name = "recordId") ID recordId) {
        return ResponseHelper.ok(approvalService.recordApprovalState(recordId));
    }

    /**
     * 审批配置列表查询(有权限)
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/configList")
    @SystemRight(SystemRightEnum.APPROVAL_MANAGE)
    public ResponseBean<ListQueryResult> configList(@RequestBody ListQueryRequestBody requestBody) {
        return listQuery(requestBody);
    }

    /**
     * 审批中心列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    public ResponseBean<ListQueryResult> listQuery(@RequestBody ListQueryRequestBody requestBody) {
        QuerySchema querySchema = requestBody.querySchema();
        Pagination pagination = requestBody.pagination();
        ListQueryResult queryResult = new ListQueryResult();
        List<Map<String, Object>> resultList = approvalService.queryListMap(querySchema, pagination);
        queryResult.setDataList(resultList);
        queryResult.setPagination(pagination);
        return new ResponseBean<>(200, null, "success", queryResult);
    }

    /**
     * 流程任务撤销
     *
     * @param entityId 实体Id
     * @return
     */
    @PostMapping("/approvalRevocation")
    @SystemRight(SystemRightEnum.APPROVAL_REVOCATION_MANAGE)
    public ResponseBean<List<ApprovalStepsVO>> approvalRevocation(@RequestParam("entityId") ID entityId) {
        approvalService.approvalRevocation(entityId);
        return ResponseHelper.ok();
    }

    /**
     * 获取任务详情
     *
     * @param entityId 实体Id
     * @return
     */
    @GetMapping("/getTaskDetailsById")
    public ResponseBean<Map<String,Object>> getTaskDetailsById(@RequestParam("entityId") ID entityId) {
        return ResponseHelper.ok(approvalService.getTaskDetailsById(entityId));
    }

    /**
     * 获取复杂工作流审批记录
     * （用于审批历史流程图的渲染）
     *
     * @param entityId 实体Id
     * @return
     */
    @GetMapping("/getHisActivityIns")
    public ResponseBean<Map<String,Object>> getHisActivityIns(@RequestParam("entityId") ID entityId) {
        return ResponseHelper.ok(approvalService.getHisActivityIns(entityId));
    }

    /**
     * 流程转审或加签
     *mai
     * @param approvalTaskOperationDTO 操作
     * @return
     */
    @PostMapping("/taskOperation")
    public ResponseBean<T> taskOperation(@RequestBody ApprovalTaskOperationDTO approvalTaskOperationDTO) {
        approvalService.taskOperation(approvalTaskOperationDTO);
        return ResponseHelper.ok();
    }

    /**
     * 修改指定流程审批人
     * @return
     */
    @PostMapping("/updateApprovalUser")
    public ResponseBean<T> updateApprovalUser(String approvalTaskId,@RequestBody List<ID> approvalUserList) {
        approvalService.updateApprovalUser(ID.valueOf(approvalTaskId),approvalUserList);
        return ResponseHelper.ok();
    }


    /**
     * 获取流程任务当前节点信息
     *
     * @param approvalTaskId 任务ID
     * @return
     */
    @GetMapping("/getApprovalTaskById")
    public ResponseBean<TaskChildNode> getApprovalTaskById(@RequestParam(value = "approvalTaskId") ID approvalTaskId) {
        return ResponseHelper.ok(approvalService.getApprovalTaskById(approvalTaskId));
    }


    /**
     * 获取流程配置去重实体
     *
     * @return
     */
    @GetMapping("/getAllApprovalConfigEntity")
    public ResponseBean<List<ApprovalConfigEntityVO>> getAllApprovalConfigEntity() {
        return ResponseHelper.ok(approvalService.getAllApprovalConfigEntity());
    }

    /**
     * 获取流程定义
     *
     * @param approvalConfigId 流程配置ID
     * @return
     */
    @GetMapping("/getFlowDefinitionByConfigId")
    public ResponseBean<ApprovalFlowNodeVO> getFlowDefinitionByConfigId(@RequestParam("approvalConfigId") String approvalConfigId) {
        return ResponseHelper.ok(approvalService.getFlowDefinitionByConfigId(approvalConfigId));
    }

    /**
     * 保存流程定义
     *
     * @param flowRootNode 流程定义对象
     * @return
     */
    @PostMapping("/saveLastApprovalFlow")
    @SystemRight(SystemRightEnum.APPROVAL_MANAGE)
    public ResponseBean<T> saveLastApprovalFlow(@RequestBody FlowRootNode flowRootNode) {
        approvalService.saveLastApprovalFlow(flowRootNode);
        return ResponseHelper.ok();
    }

    /**
     * 手动开启审批相关字段
     *
     * @param entityName 实体code
     * @return
     */
    @PostMapping("/createApprovalSystemFields")
    @SystemRight(SystemRightEnum.APPROVAL_MANAGE)
    public ResponseBean<T> createApprovalSystemFields(String entityName) {
        approvalService.createApprovalSystemFields(entityName);
        return ResponseHelper.ok();
    }

    /**
     * 启动流程
     *
     * @param approvalConfigId 流程配置ID
     * @param entityId         关联实例ID
     * @return
     */
    @PostMapping("/startApproval")
    public ResponseBean<T> startApproval(@RequestParam(value = "approvalConfigId", required = false) ID approvalConfigId
            , @RequestParam("entityId") ID entityId,@RequestBody StartApproval startApproval) {
        approvalService.startApproval(approvalConfigId, entityId,startApproval);
        return ResponseHelper.ok();
    }

    /**
     * 审批流转
     *
     * @param approvalProcessDTO 流程审批对象
     * @return
     */
    @PostMapping("/approvalProcess")
    public ResponseBean<T> approvalProcess(@RequestBody ApprovalProcessDTO approvalProcessDTO) {
        approvalService.approvalProcess(approvalProcessDTO);
        return ResponseHelper.ok();
    }

    /**
     * 获取记录对象当前节点查看字段
     *
     * @param entityId 记录对象
     * @return
     */
    @GetMapping("/currentShowAbleFields")
    public ResponseBean<List<Map<String, Object>>> currentShowAbleFields(@RequestParam("entityId") ID entityId) {
        return ResponseHelper.ok(approvalService.currentShowAbleFields(entityId));
    }

    /**
     * 撤回
     * 操作审批中任务
     * 所有任务驳回，显示状态为撤回
     */
    @GetMapping("/withdraw")
    public ResponseBean withdraw(@RequestParam(value = "approvalTaskId") ID approvalTaskId) {
        approvalService.withdraw(approvalTaskId);
        return ResponseHelper.ok();

    }

}
