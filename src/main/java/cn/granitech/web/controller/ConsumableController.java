package cn.granitech.web.controller;


import cn.granitech.business.plugins.trigger.TriggerService;
import cn.granitech.business.service.ConsumableService;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.NotificationService;
import cn.granitech.business.service.PluginService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.web.enumration.TriggerWhenEnum;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjectUtil;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 消耗品管理统一接口调用
 * @Author: Xing ShenDa
 * @Date: 2025/3/3 16:16
 */

@RestController
@RequestMapping("/consumable")
public class ConsumableController extends CrudController {

    /**
     * 持久层管理器，可以从中获取元数据信息和数据存取接口
     */
    @Resource
    PersistenceManager pm;

    /**
     * 数据操作service,用于操作实体数据
     */
    @Resource
    CrudService crudService;

    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Resource
    CallerContext callerContext;

    /**
     * 获取系统配置
     */
    @Resource
    SystemSetting systemSetting;

    /**
     * 用于发送消息
     */
    @Resource
    NotificationService notificationService;

    @Resource
    ConsumableService consumableService;


    /**
     * 汇总申领订单
     * @param request_head_list
     * @return
     */
    @RequestMapping(value = "/summarizeOrdersFrom", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> summarizeOrdersFrom(@RequestBody List<Map<String, Object>> request_head_list) {
        Map<String, Object> map = new HashMap<>();
        List<ID> request_head_ID_list = new ArrayList<>();
        List<EntityRecord> management_list = new ArrayList<>();
        BigDecimal total_material_cost = BigDecimal.ZERO;

        // 1. 处理请求数据
        for (int i = 0; i < request_head_list.size(); i++) {
            Map<String, Object> request_head_data = request_head_list.get(i);
            String recordId = String.valueOf(request_head_data.get("consumable_request_headId"));
            ID request_head_id = ID.valueOf(recordId);
            request_head_ID_list.add(request_head_id);

            BigDecimal headTotal = BigDecimal.valueOf(Double.valueOf(String.valueOf(request_head_data.get("total_material_cost"))));
            total_material_cost = total_material_cost.add(headTotal);

            List<EntityRecord> request_item_list = crudService.queryListRecord(
                    "Consumable_request_item",
                    String.format(" mdConsumable_request_headId = '%s' ", request_head_id.toString()),
                    null, null, null
            );
            management_list.addAll(request_item_list);
        }

        // 获取商品ID集合
        Set<ID> management_ID_list = management_list.stream().map(it -> {
            ID id = it.getFieldValue("material_id");
            return id;
        }).collect(Collectors.toSet());
        // 定义需要添加的商品集合
        List<EntityRecord> management_new_list = new ArrayList<>();
        // 循环获取商品详情并合并
        for (ID management_ID :management_ID_list){
            // 筛选商品
            List<EntityRecord> management_data_list = management_list.stream().filter(it -> {
                ID id = it.getFieldValue("material_id");
                return id.equals(management_ID);
            }).collect(Collectors.toList());
            // 合并商品并计算数量
            EntityRecord management_data = management_data_list.get(0);
            BigDecimal oper_number_new = BigDecimal.ZERO;
            oper_number_new = oper_number_new.add(management_data.getFieldValue("oper_number"));
            for (int j = 1; j < management_data_list.size(); j++) {
                EntityRecord management_oper_number = management_data_list.get(j);
                BigDecimal b = management_oper_number.getFieldValue("oper_number");
                oper_number_new=oper_number_new.add(b);
            }
            management_data.setFieldValue("oper_number",oper_number_new);
            // 添加商品
            management_new_list.add(management_data);
        }

        // 3. 创建汇总订单
        EntityRecord summaryRecord = crudService.newRecord("Consumable_summary");
        summaryRecord.setFieldValue("summary_time", DateTime.now());
        summaryRecord.setFieldValue("total_price", total_material_cost);
        summaryRecord.setFieldValue("link_number", request_head_ID_list.toArray(new ID[]{}));
        summaryRecord.setFieldValue("order_status",2);
        ID summaryId = crudService.create(summaryRecord);

        // 4. 创建汇总订单明细
        for (EntityRecord management_data : management_new_list) {
            ID material_id_ID = management_data.getFieldValue("material_id");
            EntityRecord material_record = crudService.queryRecordById(material_id_ID);

            EntityRecord detail = crudService.newRecord("Consumable_summary_detail");
            detail.setFieldValue("mdConsumable_summaryId", summaryId);
            detail.setFieldValue("material_id", material_id_ID);
            detail.setFieldValue("specification", management_data.getFieldValue("specification"));
            detail.setFieldValue("unit_id", management_data.getFieldValue("unit_id"));
            detail.setFieldValue("depot_id", material_record.getFieldValue("depot"));
            detail.setFieldValue("unit_price", management_data.getFieldValue("unit_price"));
            detail.setFieldValue("oper_number", management_data.getFieldValue("oper_number"));
            detail.setFieldValue("all_price", management_data.getFieldValue("all_price"));
            crudService.create(detail);
        }

        // 5. 更新申领单状态
        for (ID r_head_id : request_head_ID_list) {
            EntityRecord head_record = crudService.queryById(r_head_id);
            head_record.setFieldValue("whether_summary", true);
            crudService.updateRecord(head_record);
        }

        map.put("summaryId", summaryId);
        return ResponseHelper.ok(map);
    }

    // 生成入库单方法
    @RequestMapping(value = "/createInOrder", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> createInOrder(@RequestParam(value = "summaryId") String summaryId) {
        Map<String, Object> map = new HashMap<>();
        ID summaryid = new ID(summaryId);
        // 1. 获取汇总订单数据
        EntityRecord summaryRecord = crudService.queryById(summaryid);
        BigDecimal total_material_cost = summaryRecord.getFieldValue("total_price");
        ID[] request_head_IDs = summaryRecord.getFieldValue("link_number");

        // 2. 获取汇总订单明细
        List<EntityRecord> summaryDetails = crudService.queryListRecord(
                "Consumable_summary_detail",
                String.format(" mdConsumable_summaryId = '%s' ", summaryId.toString()),
                null, null, null
        );

        // 3. 创建入库单
        EntityRecord inHeadRecord = crudService.newRecord("Consumable_in_head");
        inHeadRecord.setFieldValue("serial_no",""); // 生成订单号
        inHeadRecord.setFieldValue("oper_time", DateTime.now());
        inHeadRecord.setFieldValue("total_price", total_material_cost);
        inHeadRecord.setFieldValue("remark", "");
        inHeadRecord.setFieldValue("isApprove", false);
        inHeadRecord.setFieldValue("order_status", 1);
        inHeadRecord.setFieldValue("link_number", request_head_IDs);
        inHeadRecord.setFieldValue("summary_id", new ID[]{summaryid});
        ID inHeadId = crudService.create(inHeadRecord);

        // 4. 创建入库单明细
        for (EntityRecord detail : summaryDetails) {
            ID material_id_ID = detail.getFieldValue("material_id");
            EntityRecord material_record = crudService.queryRecordById(material_id_ID);

            EntityRecord inItemRecord = crudService.newRecord("Consumable_in_item");
            inItemRecord.setFieldValue("mdConsumable_in_headId", inHeadId);
            inItemRecord.setFieldValue("material_id", material_id_ID);
            //inItemRecord.setFieldValue("remark", detail.getFieldValue("remark"));
            inItemRecord.setFieldValue("specification", detail.getFieldValue("specification"));
            inItemRecord.setFieldValue("unit_id", detail.getFieldValue("unit_id"));
            inItemRecord.setFieldValue("depot_id", material_record.getFieldValue("depot"));
            inItemRecord.setFieldValue("unit_price", detail.getFieldValue("unit_price"));
            inItemRecord.setFieldValue("true_price", detail.getFieldValue("unit_price"));
            inItemRecord.setFieldValue("oper_number", detail.getFieldValue("oper_number"));
            inItemRecord.setFieldValue("all_price", detail.getFieldValue("all_price"));

            // 处理供应商信息
            List<EntityRecord> material_organ_list = crudService.queryListRecord(
                    "Consumable_material_organ",
                    String.format(" material_id = '%s' ", material_id_ID.toString()),
                    null, null, null
            );

            if (ObjectUtil.isNotEmpty(material_organ_list) && material_organ_list.size() == 1) {
                EntityRecord material_organ = material_organ_list.get(0);
                inItemRecord.setFieldValue("material_organ", material_organ.id());
                inItemRecord.setFieldValue("supplier_id", material_organ.getFieldValue("supplier_id"));
            }

            crudService.create(inItemRecord);
        }
        summaryRecord.setFieldValue("order_status", 1);
        crudService.updateRecord(summaryRecord);
        map.put("inOrderId", inHeadId);
        return ResponseHelper.ok(map);
    }

   /* @RequestMapping(value = "/summarizeOrdersFrom", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> summarizeOrdersFrom(@RequestBody List<Map<String, Object>> request_head_list)  {
        // 定义返回内容
        Map<String, Object> map = new HashMap<>();
        // 定义关联申领单数据
        List<ID> request_head_ID_list = new ArrayList<>();
        // 定义商品数据集合
        List<EntityRecord> management_list = new ArrayList<>();
        // 汇总总计金额
        BigDecimal total_material_cost = BigDecimal.ZERO;
        // 循环查询数据
        for (int i = 0; i < request_head_list.size(); i++) {
            // 获取单条数据
            Map<String, Object> request_head_data = request_head_list.get(i);
            // 获取单条数据的ID
            String recordId = String.valueOf(request_head_data.get("consumable_request_headId"));
            // 数据转换
            ID request_head_id = ID.valueOf(recordId);
            // 添加关联ID
            request_head_ID_list.add(request_head_id);
            BigDecimal total_material_cost_old = BigDecimal.valueOf(Double.valueOf(String.valueOf(request_head_data.get("total_material_cost"))));
            // 获取单价总计金额
            total_material_cost = total_material_cost.add(total_material_cost_old) ;
            // 获取申请申领单商品列表
            List<EntityRecord> request_item_list = crudService.queryListRecord("Consumable_request_item", String.format(" mdConsumable_request_headId = '%s' ",request_head_id.toString()), null, null, null);
            // 申领单商品列表
            management_list.addAll(request_item_list);
        }
        // 获取商品ID集合
        Set<ID> management_ID_list = management_list.stream().map(it -> {
            ID id = it.getFieldValue("material_id");
            return id;
        }).collect(Collectors.toSet());
        // 定义需要添加的商品集合
        List<EntityRecord> management_new_list = new ArrayList<>();
        // 循环获取商品详情并合并
        for (ID management_ID :management_ID_list){
            // 筛选商品
            List<EntityRecord> management_data_list = management_list.stream().filter(it -> {
                ID id = it.getFieldValue("material_id");
                return id.equals(management_ID);
            }).collect(Collectors.toList());
            // 合并商品并计算数量
            EntityRecord management_data = management_data_list.get(0);
            BigDecimal oper_number_new = BigDecimal.ZERO;
            oper_number_new = oper_number_new.add(management_data.getFieldValue("oper_number"));
            for (int j = 1; j < management_data_list.size(); j++) {
                EntityRecord management_oper_number = management_data_list.get(j);
                BigDecimal b = management_oper_number.getFieldValue("oper_number");
                oper_number_new=oper_number_new.add(b);
            }
            management_data.setFieldValue("oper_number",oper_number_new);
            // 添加商品
            management_new_list.add(management_data);
        }
        EntityRecord entityRecord = crudService.newRecord("Consumable_summary");
        entityRecord.setFieldValue("summary_time",DateTime.now());
        entityRecord.setFieldValue("total_price",total_material_cost);
        entityRecord.setFieldValue("link_number",request_head_ID_list.toArray(new ID[]{}));
        ID id = crudService.create(entityRecord);
        for (int i = 0; i < management_new_list.size(); i++)  {
            EntityRecord management_data = management_new_list.get(i);
            // 获取商品ID(用于查询供应商)
            ID material_id_ID = management_data.getFieldValue("material_id");
            // 获取商品详情(消耗品实体)
            EntityRecord material_id_record = crudService.queryRecordById(material_id_ID);
            // 定义入库单明细数据
            EntityRecord detail = crudService.newRecord("Consumable_summary_detail");
            detail.setFieldValue("mdConsumable_summaryId",id); // 主实体ID
            detail.setFieldValue("material_id",material_id_ID); // 商品ID
            detail.setFieldValue("specification",management_data.getFieldValue("specification")); // 规格
            detail.setFieldValue("unit_id",management_data.getFieldValue("unit_id")); // 单位ID
            detail.setFieldValue("depot_id",material_id_record.getFieldValue("depot")); // 仓库ID
            detail.setFieldValue("unit_price",management_data.getFieldValue("unit_price")); // 价格
            detail.setFieldValue("oper_number",management_data.getFieldValue("oper_number")); // 数量
            detail.setFieldValue("all_price",management_data.getFieldValue("all_price")); // 金额
            crudService.create(detail);
        }

        // 定义入库单数据
        EntityRecord in_head_data = crudService.newRecord("Consumable_in_head");
        in_head_data.setFieldValue("serial_no",""); // 订单编号
        in_head_data.setFieldValue("oper_time", DateTime.now()); // 操作时间
        in_head_data.setFieldValue("total_price",total_material_cost); // 总金额
        in_head_data.setFieldValue("remark",""); // 备注
        in_head_data.setFieldValue("isApprove",false); // 是否审批
        in_head_data.setFieldValue("order_status",1); // 订单状态(1:待入库,2:已入库)
        in_head_data.setFieldValue("link_number", request_head_ID_list.toArray(new ID[]{})); // 关联申领单ID(多对多引用)
        in_head_data.setFieldValue("summary_id", new ID[]{id}); // 关联申领单ID(多对多引用)
        // 生成入库单并返回ID
        ID in_head_data_ID = crudService.create(in_head_data);
        // 循环添加商品
        for (int i = 0; i < management_new_list.size(); i++)  {
            EntityRecord management_data = management_new_list.get(i);
            // 获取商品ID(用于查询供应商)
            ID material_id_ID = management_data.getFieldValue("material_id");
            // 获取商品详情(消耗品实体)
            EntityRecord material_id_record = crudService.queryRecordById(material_id_ID);
            // 定义入库单明细数据
            EntityRecord in_item_data = crudService.newRecord("Consumable_in_item");
            in_item_data.setFieldValue("mdConsumable_in_headId",in_head_data_ID); // 主实体ID
            in_item_data.setFieldValue("material_id",material_id_ID); // 商品ID
            in_item_data.setFieldValue("remark",management_data.getFieldValue("remark")); // 备注
            in_item_data.setFieldValue("specification",management_data.getFieldValue("specification")); // 规格
            in_item_data.setFieldValue("unit_id",management_data.getFieldValue("unit_id")); // 单位ID
            in_item_data.setFieldValue("depot_id",material_id_record.getFieldValue("depot")); // 仓库ID
            in_item_data.setFieldValue("unit_price",management_data.getFieldValue("unit_price")); // 价格
            in_item_data.setFieldValue("true_price",management_data.getFieldValue("unit_price")); // 实际价格
            in_item_data.setFieldValue("oper_number",management_data.getFieldValue("oper_number")); // 数量
            in_item_data.setFieldValue("all_price",management_data.getFieldValue("all_price")); // 金额
            // 根据商品id查询商品供应关系
            List<EntityRecord> material_organ_list = crudService.queryListRecord("Consumable_material_organ", String.format(" material_id = '%s' ", material_id_record.id().getId()), null, null, null);
            if (ObjectUtil.isNotEmpty(material_organ_list)) {
                // 获取商品供应关系
                if (material_organ_list.size() == 1) {
                    EntityRecord material_organ = material_organ_list.get(0);
                    in_item_data.setFieldValue("material_organ",material_organ.id()); // 商品供应关系
                    in_item_data.setFieldValue("supplier_id",material_organ.getFieldValue("supplier_id")); // 供应商ID
                }
            }
            crudService.create(in_item_data);
        }
        // 循环修改申领单数据
        for (ID r_head_id : request_head_ID_list) {
            EntityRecord head_id_entity = crudService.queryById(r_head_id);
            head_id_entity.setFieldValue("whether_summary",true);
            crudService.updateRecord(head_id_entity);
        }
        return ResponseHelper.ok(map);
    }*/

    /**
     * 领用功能(创建出库单)
     * @param recordId
     * @return
     */
    @RequestMapping(value = "/consumingOrder", method = RequestMethod.POST)
    public ResponseBean<Boolean> consumingOrder(@RequestParam String recordId)  {
        ID id = ID.valueOf(recordId); // 获取申领单ID
        EntityRecord head_id_entity = crudService.queryById(id);
        head_id_entity.setFieldValue("status",5);
        crudService.updateRecord(head_id_entity);

        //目标数据
        EntityRecord triggerRecord = crudService.newRecord("Consumable_out_head");
        //根据字段映射关系赋值
        triggerRecord.setFieldValue("serial_no", "");
        triggerRecord.setFieldValue("total_price",head_id_entity.getFieldValue("total_material_cost"));
        triggerRecord.setFieldValue("oper_time", DateTime.now());
        triggerRecord.setFieldValue("applicant", head_id_entity.getFieldValue("applicant"));
        triggerRecord.setFieldValue("remark", "");
        //保存目标数据
        ID triggerRecordId = crudService.create(triggerRecord);
        //手动触发触发器
        PluginService pluginService = ContextAwareHolder.loadContextAware().getBean(PluginService.class);
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null) {
            triggerService.executeTrigger(TriggerWhenEnum.CREATE, triggerRecordId, triggerService.getTriggerLock());
        }
        //获取源记录的子实体数据
        List<EntityRecord> subRecords = crudService.queryListRecord("Consumable_request_item", String.format(" mdConsumable_request_headId = '%s' ",head_id_entity.id().toString()), null, null, null);
        // 循环子实体数据
        for (EntityRecord subRecord : subRecords) {
            // 获取商品详情(消耗品实体)
            EntityRecord material_id_record = crudService.queryRecordById(subRecord.getFieldValue("material_id"));
            //目标数据
            EntityRecord triggerSubRecord = crudService.newRecord("Consumable_out_item");
            triggerSubRecord.setFieldValue("mdConsumable_out_headId",triggerRecordId);
            //根据字段映射关系赋值
            triggerSubRecord.setFieldValue("material_id",subRecord.getFieldValue("material_id"));
            triggerSubRecord.setFieldValue("oper_number",subRecord.getFieldValue("oper_number"));
            triggerSubRecord.setFieldValue("unit_price",subRecord.getFieldValue("unit_price"));
            triggerSubRecord.setFieldValue("all_price",subRecord.getFieldValue("all_price"));
            triggerSubRecord.setFieldValue("specification",subRecord.getFieldValue("specification"));
            triggerSubRecord.setFieldValue("unit_id",subRecord.getFieldValue("unit_id"));
            triggerSubRecord.setFieldValue("remark",subRecord.getFieldValue("remark"));
            triggerSubRecord.setFieldValue("depot_id",material_id_record.getFieldValue("depot"));
            //保存目标数据
            crudService.create(triggerSubRecord);
        }
        return ResponseHelper.ok();
    }




    /**
     * 入库功能(自动修改关联的申领单状态[待领用])
     * @param recordId
     * @return
     */
    @RequestMapping(value = "/storageAction", method = RequestMethod.POST)
    public ResponseBean<Boolean> storageAction(@RequestBody Map<String,Object> data,@RequestParam String recordId)  {
        ID id = ID.valueOf(recordId); // 采购入库订单
        EntityRecord in_head_id_entity = crudService.queryById(id);
        data.put("order_status",2);
        data.put("oper_time",DateTime.now());
        saveRecord("Consumable_in_head",recordId,data);
        //手动触发触发器
        PluginService pluginService = ContextAwareHolder.loadContextAware().getBean(PluginService.class);
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null) {
            triggerService.executeTrigger(TriggerWhenEnum.UPDATE, id, triggerService.getTriggerLock());
        }

        ID[] ids = in_head_id_entity.getFieldValue("link_number");
        List<ID> idList = Arrays.asList(ids);
        // 循环并修改关联的申领单状态
        for (ID link_id : idList) {
            EntityRecord link_head_id_entity = crudService.queryById(link_id);
            link_head_id_entity.setFieldValue("status",4);
            crudService.updateRecord(link_head_id_entity);
            //手动触发触发器
            if (triggerService != null) {
                triggerService.executeTrigger(TriggerWhenEnum.UPDATE, link_id, triggerService.getTriggerLock());
            }
        }
        return ResponseHelper.ok();
    }

    /**
     * 消耗品管理上图下表
     * @param
     * @return
     */
    @RequestMapping(value = "/getConsumable", method = RequestMethod.POST)
    public ResponseBean getConsumable(){
        return ResponseHelper.ok(consumableService.getConsumable());
    }


    /**
     * 消耗品项目物品管理的数据查询
     *
     * @param
     * @return
     */
    @RequestMapping(value = "/getConsumableProject", method = RequestMethod.GET)
    public ResponseBean getConsumableProject(@RequestParam(required = false, name = "projectname") String projectName) {
        List<Map<String, Object>> consumableProject = consumableService.getConsumableProject(projectName);
        return ResponseHelper.ok(consumableProject);
    }


    /**
     * 根据项目查询消耗品名称，规格，单位，入库和出库数量，价格（单价），金额（为数量*价格）
     *
     * @param
     * @return
     */
    @RequestMapping(value = "/getConsumableProjectStatistics", method = RequestMethod.POST)
    public ResponseBean getConsumableProjectStatistics(@RequestBody(required = false) Map<String, Object> map) {
        Map<String, Object> result = consumableService.getConsumableProjectStatistics(map);
        return ResponseHelper.ok(result);

    }

    @RequestMapping(value = "/selectCateory", method = RequestMethod.POST)
    public ResponseBean selectCateory() {
        List<Map<String, Object>> result = consumableService.selectCateory();
        return ResponseHelper.ok(result);

    }

    @RequestMapping(value = "/selectCateoryType", method = RequestMethod.POST)
    public ResponseBean selectCateoryType() {
        List<Map<String, Object>> result = consumableService.selectCateoryType();
        return ResponseHelper.ok(result);

    }

    @RequestMapping(value = "/selectconsumable", method = RequestMethod.POST)
    public ResponseBean selectconsumable() {
        List<Map<String, Object>> result = consumableService.selectconsumable();
        return ResponseHelper.ok(result);

    }

    @RequestMapping(value = "/selectConsumableCategory", method = RequestMethod.POST)
    public ResponseBean selectConsumableCategory(@RequestBody(required = false) Map<String, Object> dataMap) {
        List<Map<String, Object>> result = consumableService.selectConsumableCategory(dataMap);
        return ResponseHelper.ok(result);

    }

    @PostMapping("/SaveToCart")
    public ResponseBean<Integer> SaveToCart(@RequestBody Map<String, Object> dataMap){
        int b = consumableService.SaveToCart(dataMap);
        return ResponseHelper.ok(b);
    }

    @GetMapping("/queryCart")
    public ResponseBean<List<Map<String, Object>>> queryCart(String consumable_request_headId){
        List<Map<String, Object>> maps = consumableService.queryCart(consumable_request_headId);
        return ResponseHelper.ok(maps);
    }

    @PostMapping("/createConsumableHead")
    public ResponseBean<List<Map<String, Object>>> createConsumableHead() {
        try {
            //判断是否已有未提交的申领单
            String departmentId = callerContext.getDepartmentId();
            EntityRecord entityRecord = crudService.queryOneRecord("Consumable_request_head", "status=1 and dept_id='"+departmentId+"'", null, "createdOn desc", null);
            if (entityRecord != null){
                Map<String, Object> data = new HashMap<>();
                data.put("headId", entityRecord.getFieldValue("consumable_request_headId"));
                List<Map<String, Object>> dataList = new ArrayList<>();
                dataList.add(data);
                return ResponseHelper.ok(dataList);
            }
            // 1. 获取当前登录用户ID
            String callerId = callerContext.getCallerId();
            if (callerId == null || callerId.isEmpty()) {
                return ResponseHelper.fail("未获取到登录用户信息");
            }
            String deptid=getStringParam();
            // 2. 创建新的申领单头记录
            EntityRecord headRecord = crudService.newRecord("Consumable_request_head");

            // 3. 设置申领单基本信息
            headRecord.setFieldValue("applicant", callerId);  // 创建人ID
            headRecord.setFieldValue("application_time", new java.sql.Timestamp(System.currentTimeMillis()));
            headRecord.setFieldValue("status", 1);
            headRecord.setFieldValue("belong_to_month", new java.sql.Date(System.currentTimeMillis()));
            headRecord.setFieldValue("is_special_item",false);
            headRecord.setFieldValue("whether_excess", false);
            headRecord.setFieldValue("whether_summary", false);
            headRecord.setFieldValue("total_material_cost", BigDecimal.ZERO);
            headRecord.setFieldValue("dept_id",deptid);
            //生成申请单编号
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            String formattedDate = LocalDate.now().format(dateTimeFormatter);
            String sql1="SELECT autoid\n" +
                    "FROM t_consumable_request_head\n" +
                    "ORDER BY createdon DESC  \n" +
                    "LIMIT 1";
            Map<String, Object> map = crudService.queryMapBySql(sql1);
            Long autoid = Long.valueOf(map.get("autoid").toString())+1;
            String serialNo = "SLD" + formattedDate + "0"+ autoid;
            headRecord.setFieldValue("serial_no", serialNo);

            // 4. 保存记录到数据库
            ID headid = crudService.create(headRecord);

            // 6. 返回成功结果，包含申领单ID
            Map<String, Object> data = new HashMap<>();
            data.put("headId", headid);
            List<Map<String, Object>> dataList = new ArrayList<>();
            dataList.add(data);
            return ResponseHelper.ok(dataList);
        } catch (Exception e) {
            // 异常处理
            return ResponseHelper.fail("创建申领单失败：" + e.getMessage());
        }
    }
    private String getStringParam() {
        String callerId = callerContext.getCallerId();
        EntityRecord entityRecord = crudService.queryOneRecord("User_details", String.format("user_id='%s'", callerId), null, null, null);
        if (ObjectUtil.isNotEmpty(entityRecord)) {
            String userDetailsId = entityRecord.id().getId();
            Object fieldValue = entityRecord.getFieldValue("ownerDepartment");
            return fieldValue != null ? fieldValue.toString().trim() : null;
        }
        return null;
    }

    /**
     * 获取部门额度
     * @return
     */
    @GetMapping("/getDeptLimitAmount")
    public ResponseBean<Map<String, Object>> getDeptLimitAmount() {
        return ResponseHelper.ok(consumableService.getDeptLimitAmount());
    }

    /**
     * 提交购物车
     * @param dataMap
     * @return
     */
    @PostMapping("/submitShoppingCart")
    public ResponseBean submitShoppingCart(@RequestBody Map<String, Object> dataMap){
        consumableService.submitShoppingCart(dataMap);
        return ResponseHelper.ok();
    }

    /**
     * 购物车商品数量处理
     * @param dataMap
     * @return
     */
    @PutMapping("/quantityProcessing")
    public ResponseBean quantityProcessing(@RequestBody Map<String, Object> dataMap){
        consumableService.quantityProcessing(dataMap);
        return ResponseHelper.ok();
    }

    /**
     * 判断商品是否消耗过快
     * @param id
     * @return
     */
    @GetMapping("/isItConsumedTooQuickly")
    public ResponseBean isItConsumedTooQuickly(String id){
        return ResponseHelper.ok(consumableService.isItConsumedTooQuickly(id));
    }

}
