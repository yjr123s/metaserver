package cn.granitech.web.controller;

import cn.granitech.aop.annotation.Lock;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.LayoutService;
import cn.granitech.business.service.NotificationService;
import cn.granitech.business.service.ShareAccessService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.FilterHelper;
import cn.granitech.util.MetadataHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.pojo.*;
import cn.granitech.web.pojo.filter.Filter;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用接口
 *
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/10 15:27
 * @Version: 1.0
 */

@RestController
@RequestMapping("/crud")
public class CrudController extends BaseController {

    @Autowired
    CrudService crudService;

    @Resource
    NotificationService notificationService;

    @Resource
    ShareAccessService shareAccessService;

    @Resource
    LayoutService layoutService;

    @Resource
    PersistenceManager pm;

    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        QuerySchema querySchema = requestBody.querySchema();
        Pagination pagination = requestBody.pagination();
        List<Map<String, Object>> resultList = crudService.queryListMap(querySchema, pagination);
        List<Map<String, Object>> statisticsList = crudService.queryListStatistics(querySchema, requestBody.getStatistics());

        ListQueryResult queryResult = new ListQueryResult();
        queryResult.setDataList(resultList);
        queryResult.setStatisticsList(statisticsList);
        queryResult.setPagination(pagination);
        return new ResponseBean<>(200, null, "success", queryResult);
    }


    /**
     * 根据id查询数据
     *
     * @return
     */
    @RequestMapping("/queryById")
    public ResponseBean<Map<String, Object>> queryById(String entityId, String fieldNames,@RequestBody(required = false) QueryRecordParams queryRecordParams) {
        ID recordId = new ID(entityId);
        fieldNames = MetadataHelper.entityFieldFilter(EntityHelper.getEntity(recordId.getEntityCode()), fieldNames);
        Map<String, Object> queryResult = crudService.queryMapById(recordId, queryRecordParams,StringUtils.isBlank(fieldNames) ? null : fieldNames.split(","));
        return new ResponseBean<>(200, null, "success", queryResult);
    }

    /**
     * 初始化列表数据
     *
     * @param entityName 实体类名称
     * @return
     */
    @RequestMapping("/initDataList")
    public ResponseBean<ListQueryResult> initDataListView(@RequestParam("entity") String entityName) throws IllegalAccessException, InstantiationException, JsonProcessingException {
        ListQueryResult queryResult = crudService.getDataLiveViewAndData(entityName);

        return new ResponseBean<>(200, null, "success", queryResult);
    }

    /**
     * 引用字段查询
     *
     * @param entityName   实体类名称
     * @param refFieldName 引用名称
     * @param pageNo       页数
     * @param pageSize     页大小
     * @param queryText    快速搜索文本
     * @param extraFilter  默认过滤条件
     * @param formFilter   表单过滤条件
     * @return
     */
    @RequestMapping("/refFieldQuery")
    public ResponseBean<ReferenceQueryResult> queryReferenceFieldRecord(@RequestParam("entity") String entityName,
                                                                        @RequestParam("refField") String refFieldName,
                                                                        @RequestParam("pageNo") Integer pageNo,
                                                                        @RequestParam("pageSize") Integer pageSize,
                                                                        @RequestParam("queryText") String queryText,
                                                                        @RequestParam(value = "sort", required = false) String sort,
                                                                        @RequestParam(value = "extraFilter", required = false) String extraFilter,
                                                                        @RequestBody(required = false) Filter formFilter) {

        ReferenceQueryResult queryResult = crudService.queryReferenceFieldRecord(entityName, refFieldName,
                pageNo, pageSize, queryText, extraFilter,sort, formFilter, null);
        return ResponseHelper.ok(queryResult, "success");
    }

    /**
     * 引用字段查询
     *
     * @param entityName   实体类名称
     * @param refFieldName 引用名称
     * @param pageNo       页数
     * @param pageSize     页大小
     * @param extraFilter  默认过滤条件
     * @param formFilters   表单过滤条件 (数组)
     * @return
     */
    @Lock
    @RequestMapping("/refFieldQuery2")
    public ResponseBean<ReferenceQueryResult> queryReferenceFieldRecord2(@RequestParam("entity") String entityName,
                                                                        @RequestParam("refField") String refFieldName,
                                                                        @RequestParam("pageNo") Integer pageNo,
                                                                        @RequestParam("pageSize") Integer pageSize,
                                                                        @RequestParam(value = "sort", required = false) String sort,
                                                                        @RequestParam(value = "extraFilter", required = false) String extraFilter,
                                                                        @RequestBody(required = false) List<Filter> formFilters) {
        ReferenceQueryResult queryResult = crudService.queryReferenceFieldRecord(entityName, refFieldName,
                pageNo, pageSize, "", extraFilter,sort, formFilters.get(0), formFilters.get(1));
        return ResponseHelper.ok(queryResult, "success");
    }

    /**
     * 保存引用字段的查询面板
     * @param entityName
     * @param refFieldName
     * @param filter
     * @return
     */
    @RequestMapping("/saveRefFilterPanel")
    public ResponseBean<Boolean> saveReferenceFilterPanel(@RequestParam("entity") String entityName,
                                                          @RequestParam("refField") String refFieldName,
                                                          @RequestBody Filter filter) {
        crudService.saveReferenceFilterPanel(entityName, refFieldName, filter);
        return ResponseHelper.ok();
    }

    /**
     * 表单创建查询
     *
     * @param entityName 实体类名称
     * @return
     */
    @RequestMapping("/formCreateQuery")
    public ResponseBean<FormQueryResult> queryFormDataForCreate(@RequestParam("entity") String entityName) throws IllegalAccessException, IOException, InstantiationException {
        FormQueryResult formQueryResult = crudService.queryFormDataForCreate(entityName);
        return ResponseHelper.ok(formQueryResult, "success");
    }

    /**
     * 表单更新查询
     *
     * @param entityName 实体类名称
     * @return
     */
    @RequestMapping("/formUpdateQuery")
    public ResponseBean<FormQueryResult> queryFormDataForUpdate(@RequestParam("entity") String entityName, @RequestParam("id") String recordId) {
        FormQueryResult formQueryResult = crudService.queryFormDataForUpdate(entityName, recordId);
        return ResponseHelper.ok(formQueryResult, "success");
    }

    /**
     * 表单视图查询
     *
     * @param entityName 实体类名称
     * @return
     */
    @RequestMapping("/formViewQuery")
    public ResponseBean<FormQueryResult> queryFormDataForView(@RequestParam("entity") String entityName, @RequestParam("id") String recordId) throws IllegalAccessException, IOException, InstantiationException {
        FormQueryResult formQueryResult = crudService.queryFormDataForUpdate(entityName, recordId);
        return ResponseHelper.ok(formQueryResult, "success");
    }

    /**
     * 保存、更新实体接口
     *
     * @param entityName 实体类名称
     * @param recordId   实体类ID
     * @param dataMap    映射对象
     * @return
     */
    @RequestMapping("/saveRecord")
    public ResponseBean<FormQueryResult> saveRecord(@RequestParam("entity") String entityName, @RequestParam(value = "id", required = false) String recordId, @RequestBody Map<String, Object> dataMap) {
        EntityHelper.clearOnlyUpdateByTriggerField(entityName,dataMap);
        FormQueryResult formQueryResult = crudService.saveRecord(entityName, recordId, dataMap);
        return ResponseHelper.ok(formQueryResult, "success");
    }


    /**
     * 保存、更新实体接口并提交审核
     *
     * @param entityName 实体类名称
     * @param recordId   实体类ID
     * @param dataMap    映射对象
     * @return
     */
    @RequestMapping("/saveRecordAndStartProcess")
    public ResponseBean<FormQueryResult> saveRecordAndStartProcess(@RequestParam("entity") String entityName
            , @RequestParam(value = "id", required = false) String recordId
            , @RequestParam(value = "approvalConfigId", required = false) String approvalConfigId, @RequestBody Map<String, Object> dataMap) {
        EntityHelper.clearOnlyUpdateByTriggerField(entityName,dataMap);
        FormQueryResult formQueryResult = crudService.saveRecordAndStartProcess(entityName, recordId,approvalConfigId, dataMap);
        return ResponseHelper.ok(formQueryResult, "success");
    }


    /**
     * 复制记录接口
     *
     * @param param 批量操作对象
     * @return
     */
    @RequestMapping("/cloneRecord")
    public ResponseBean<List<ID>> cloneRecord(@RequestBody BatchOperation param) {
        List<ID> saveIdList = crudService.cloneRecord(param.getRecordIds(), param.getCascades(), param.getSkipDuplicationCheck());
        return ResponseHelper.ok(saveIdList, "success");
    }

    /**
     * 批量保存接口
     *
     * @return
     */
    @RequestMapping("/updateRecordList")
    public ResponseBean<Integer> updateRecordList(@RequestBody Map<String,Object> paramMap) {
        String entityName = (String)paramMap.get("entityName");
        List<String> recordIdList = (List<String>)paramMap.get("recordIdList");
        Map<String, Object> dataMap= (Map<String, Object>)paramMap.get("dataMap");

        int successNum = recordIdList.size();
        for (String recordId : recordIdList) {
            try {
                crudService.saveRecord(entityName, recordId, dataMap);
            } catch (Exception e) {
                successNum--;
            }
        }
        return ResponseHelper.ok(successNum, "success");
    }


    /**
     * 分配
     *
     * @param param 批量操作对象
     * @return
     */
    @RequestMapping("/assignRecord")
    public ResponseBean<Integer> assignRecord(@RequestBody BatchOperation param) {
        int successCount = crudService.assignRecord(ID.valueOf(param.getToUser()), param.getRecordIds(), param.getCascades());
        return ResponseHelper.ok(successCount, "success");
    }

    /**
     * 共享
     *
     * @return
     */
    @PostMapping("/shareRecord")
    public ResponseBean shareRecord(@RequestBody BatchOperation param) {
        int successCount = shareAccessService.shareRecord(param.getRecordIds(), param.getToUsersId(), param.getCascades(), param.isWithUpdate());
        return ResponseHelper.ok(successCount);
    }

    /**
     * 取消共享
     *
     * @return
     */
    @PostMapping("/cancelShareRecord")
    public ResponseBean cancelShareRecord(@RequestParam("userType") Integer userType, @RequestBody BatchOperation param) {
        int successCount = shareAccessService.cancelShareRecord(userType, param.getRecordIds(), param.getToUsersId());
        return ResponseHelper.ok(successCount);
    }

    /**
     * 删除实体数据接口
     *
     * @param param
     * @return
     */
    @RequestMapping("/deleteRecord")
    public ResponseBean deleteRecord(@RequestBody BatchOperation param) {
        int count = crudService.delete(param.getRecordIds(), param.getCascades(), "手动删除");
        return ResponseHelper.ok(count, "success");
    }


    /**
     * 获取源实体 引用的实体列表
     *
     * @param entityName 源实体
     * @param fieldName  引用字段名称
     * @return
     */
    @GetMapping("getEntityCodeList")
    public ResponseBean<List<Map<String, Object>>> getEntityCodeList(String entityName
            , @RequestParam(defaultValue = "entityCode") String fieldName
            , String appAbbr) {
        List<Map<String, Object>> resultList = crudService.queryEntityCodeListByEntity(entityName, fieldName, appAbbr);
        return ResponseHelper.ok(resultList);
    }


    /**
     * 获取实体字段
     * 不包含引用，多引用字段
     *
     * @param entityCode     实体名称
     * @param queryReference 是否查询引用实体的字段（单引用）
     * @param queryReserved  是否查询系统字段
     * @param firstReference 是否查询一层引用（不查引用字段）
     * @param queryReferenceList 是否查询多引用
     * @param queryAnyReference 是否查询任意引用
     * @return
     */
    @GetMapping("queryEntityFields")
    public ResponseBean<List<Map<String, Object>>> queryEntityFields(int entityCode, @RequestParam(defaultValue = "false") boolean queryReference,
                                                                     @RequestParam(defaultValue = "false") boolean queryReserved,
                                                                     @RequestParam(defaultValue = "false") boolean firstReference,
                                                                     @RequestParam(defaultValue = "false") boolean queryReferenceList,
                                                                     @RequestParam(defaultValue = "false") boolean queryAnyReference) {
        List<Map<String, Object>> resultList = crudService.queryEntityFields(entityCode, queryReference, queryReserved, firstReference, queryReferenceList, queryAnyReference);
        return ResponseHelper.ok(resultList);
    }



    /**
     * 获取实体引用字段引用实体的字段
     * 不包含引用，多引用字段
     *
     * @param entityName     实体名称
     * @param fieldName     实体字段
     * @param queryReference 是否查询引用实体的字段（单引用）
     * @param queryReserved  是否查询系统字段
     * @param firstReference 是否查询一层引用（不查引用字段）
     * @return
     */
    @GetMapping("queryReferToEntityFields")
    public ResponseBean<Map<String, Object>> queryReferToEntityFields(String entityName,String fieldName, @RequestParam(defaultValue = "false") boolean queryReference,
                                                                     @RequestParam(defaultValue = "false") boolean queryReserved,
                                                                     @RequestParam(defaultValue = "false") boolean firstReference) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if(!entity.containsField(fieldName) || !entity.getField(fieldName).getType().equals(FieldTypes.REFERENCE)){
            ResponseHelper.ok(null);
        }
        Entity referTo = entity.getField(fieldName).getReferTo().iterator().next();
        List<Map<String, Object>> fieldList = crudService.queryEntityFields(referTo.getEntityCode(), queryReference, queryReserved, firstReference);
        Map<String, Object> result = new HashMap<>();
        result.put("fieldList",fieldList);
        result.put("field",entity.getField(fieldName));
        return ResponseHelper.ok(result);
    }



    /**
     * 按树形结构查询出实体数据
     * @param entityName 实体名称
     * @param parentFieldName 父级Id字段
     * @return
     */
    @GetMapping("/queryRecordTree")
    public ResponseBean<List<Map<String,Object>>> queryRecordTree(String entityName,String parentFieldName){
        return ResponseHelper.ok(crudService.queryRecordTree(entityName,parentFieldName));
    }

    /**
     * 自定义 按树形结构查询出实体数据
     * @param entityName 实体名称
     * @param parentFieldName 父级Id字段
     *  @param filter 查询条件
     * @return
     */
    @GetMapping("/queryRecordTreeFilter")
    public ResponseBean<List<Map<String,Object>>> queryRecordTree(String entityName,
                                                                  String parentFieldName,String filter){
        return ResponseHelper.ok(crudService.queryRecordTree(entityName,parentFieldName,filter));
    }

    /**
     * tree懒加载
     * @param entityName 实体名称
     * @param parentFieldName 父级Id字段
     *  @param filter 查询条件
     * @return
     */
    @GetMapping("/queryRecordTreeLazyLoading")
    public ResponseBean<List<Map<String,Object>>> queryRecordTreeLazyLoading(String entityName,
                                                                  String parentFieldName,String filter){
        return ResponseHelper.ok(crudService.queryRecordTreeLazyLoading(entityName,parentFieldName,filter));
    }


    /**
     * 获取明细实体的字段
     * @param entityName     实体名称
     * @return
     */
    @GetMapping("queryDetailEntityFields")
    public ResponseBean<List<Map<String, Object>>> queryDetailEntityFields(String entityName) {
        List<Map<String, Object>> result = new ArrayList<>();

        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Map<String, Object> entityMap = new HashMap<>();
        entityMap.put("entityName",entity.getName());
        entityMap.put("entityLabel",entity.getLabel());
        entityMap.put("entityCode",entity.getEntityCode());
        entityMap.put("fieldList",crudService.queryEntityFields(entity.getEntityCode(), false, false, true));
        result.add(entityMap);

        entity.getDetailEntitySet().forEach(detailEntity -> {
            Map<String, Object> detailMap = new HashMap<>();
            detailMap.put("entityName",detailEntity.getName());
            detailMap.put("entityLabel",detailEntity.getLabel());
            detailMap.put("entityCode",detailEntity.getEntityCode());
            detailMap.put("fieldList",crudService.queryEntityFields(detailEntity.getEntityCode(), false, false, true));
            result.add(detailMap);
        });
        return ResponseHelper.ok(result);
    }


    /**
     * 获取实体字段
     * 不包含引用，多引用字段
     *
     * @param entityCodeList 实体code集合
     * @param queryReference 是否查询引用实体的字段（单引用）
     * @param queryReserved  是否查询系统字段
     * @param firstReference 是否查询一层引用（不查引用字段）
     * @return
     */
    @PostMapping("queryEntityListFields")
    public ResponseBean<Map<Integer, Object>> queryEntityListFields(@RequestBody List<Integer> entityCodeList, @RequestParam(defaultValue = "false") boolean queryReference,
                                                                     @RequestParam(defaultValue = "false") boolean queryReserved,
                                                                     @RequestParam(defaultValue = "false") boolean firstReference) {
        Map<Integer, Object> result = new HashMap<>();
        entityCodeList.forEach(entityCode -> {
            result.put(entityCode,crudService.queryEntityFields(entityCode, queryReference, queryReserved, firstReference));
        });
        return ResponseHelper.ok(result);
    }



    /**
     * 获取可用的列显示字段
     * 不包含引用，多引用字段
     *
     * @param entityCode     实体名称
     * @return
     */
    @GetMapping("queryEntityListableFields")
    public ResponseBean<List<Map<String, Object>>> queryEntityListableFields(int entityCode) {
        List<Map<String, Object>> resultList = crudService.queryEntityListableFields(entityCode);
        return ResponseHelper.ok(resultList);
    }

    /**
     * 获取可用的列显示字段
     *
     * @return
     */
    @GetMapping("queryEntityListableFieldsByRefField")
    public ResponseBean<List<Map<String, Object>>> queryEntityListableFields(@RequestParam("entity") String entityName,
                                                                             @RequestParam("field") String fieldName) {
        List<Map<String, Object>> resultList = crudService.queryEntityListableFields(EntityHelper.getEntity(entityName).getField(fieldName).getReferTo().iterator().next().getEntityCode());
        return ResponseHelper.ok(resultList);
    }



    /**
     * 高级查询表达式校验
     *
     * @param equation
     * @return
     */
    @RequestMapping("/testEquation")
    public ResponseBean<Boolean> testEquation(String equation) {
        if (!StringUtils.isBlank(equation)) {
            String valid = FilterHelper.validEquation(equation);
            if (valid == null) {
                return ResponseHelper.fail("高级表达式格式错误！");
            }
        }
        return ResponseHelper.ok();
    }


    /**
     * 用户状态检查
     *
     * @return
     */
    @RequestMapping("/checkStatus")
    public ResponseBean<Map<String, Object>> checkStatus() {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("noteCount", notificationService.queryNoteCount());
        return ResponseHelper.ok(resultMap);
    }


    /**
     * 分组项查询
     *
     * @param groupQuery
     * @return
     */
    @RequestMapping("/groupTreeQuery")
    public ResponseBean groupTreeQuery(@RequestBody GroupQueryRequestBody groupQuery) {
        Filter defaultFilter = layoutService.getDefaultFilter(groupQuery.getEntityName());
        if (defaultFilter != null) {
            List<Filter> filterList = groupQuery.getFilterList();
            if(filterList == null){
                filterList = new ArrayList<>();
            }
            filterList.add(defaultFilter);
        }
        return new ResponseBean<>(200, null, "success", crudService.groupTreeQuery(groupQuery));
    }


}
