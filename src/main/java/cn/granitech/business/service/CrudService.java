package cn.granitech.business.service;

import cn.granitech.aop.annotation.CrudAspectAnnotation;
import cn.granitech.business.plugins.expand.DeleteAspectService;
import cn.granitech.business.plugins.expand.SaveAspectService;
import cn.granitech.business.plugins.trigger.TriggerLock;
import cn.granitech.business.plugins.trigger.TriggerService;
import cn.granitech.business.query.QueryHelper;
import cn.granitech.business.query.SelectStatement;
import cn.granitech.exception.EntityRecordNotFoundException;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.ReservedFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.DataQuery;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.RecordQuery;
import cn.granitech.variantorm.persistence.cache.QueryCache;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.enumration.CalcModeEnum;
import cn.granitech.web.enumration.EntityExtraAttrEnum;
import cn.granitech.web.enumration.TriggerWhenEnum;
import cn.granitech.web.pojo.*;
import cn.granitech.web.pojo.filter.Filter;
import cn.granitech.web.pojo.layout.FieldProps;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/10 12:31
 * @Version: 1.0
 */

@Service
public class CrudService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    PersistenceManager pm;

    @Autowired
    UserService userService;

    @Autowired
    OptionManagerService optionManagerService;

    @Autowired
    TagManagerService tagManagerService;

    @Resource
    RevisionHistoryService revisionHistoryService;

    @Resource
    RightManager rightManager;

    @Resource
    ShareAccessService shareAccessService;

    @Resource
    NotificationService notificationService;

    @Resource
    ApprovalService approvalService;

    @Resource
    PluginService pluginService;

    @Resource
    LayoutService layoutService;

    @Resource
    EntityManagerService entityManagerService;

    @Resource
    private SystemPermissionService systemPermissionService;



    public <T extends BasePojo> T newPojo(String entityName, Class<T> pojoClass) throws IllegalAccessException,
            InstantiationException {
        T pojo = pojoClass.newInstance();
        EntityRecord entityRecord = newRecord(entityName);
        pojo.setEntityRecord(entityRecord);
        return pojo;
    }


    public <T extends BasePojo> ID create(T pojo) {
        return create(pojo.getEntityRecord());
    }

    @Transactional(propagation = Propagation.NESTED)
    public ID create(EntityRecord record) {
        if (!callerContext.checkCreateRight(record)) {
            throw new ServiceException("当前登录用户没有权限！");
        }
        super.createRecord(record);

        //执行触发器
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null)
            triggerService.executeTrigger(TriggerWhenEnum.CREATE, record.id(), triggerService.getTriggerLock());

        return record.id();
    }

    public <T extends BasePojo> T update(T pojo) {
        update(pojo.getEntityRecord());
        return pojo;
    }

    @Transactional(propagation = Propagation.NESTED)
    public EntityRecord update(EntityRecord record) {
        EntityRecord entityRecord = queryRecordById(record.id());  //先从数据库加载已有记录
        if (entityRecord == null) {
            throw new EntityRecordNotFoundException("实体记录不存在，可能已被删除: " + record.id().toString());
        }

        if (!callerContext.checkUpdateRight(entityRecord)) {
            Entity entity = record.getEntity();
            //明细实体排除 且任务审批中，当前用户不是审批人，则无权限修改
            if (!entity.isDetailEntityFlag() ) {
                throw new ServiceException("当前登录用户没有权限！");
            }
        }

        //审核中修改校验
        approvalService.checkFieldsApprovalRight(record);

        //过滤掉客户未修改的数据
        Map<String, Object> updateMap = EntityHelper.getUpdateMap(entityRecord.getEntity(), record.getValuesMap(), entityRecord.getValuesMap());

        super.updateRecord(record);

        //更新加入历史记录
        revisionHistoryService.recordHistory(record.id(), RevisionHistoryService.REVISION_TYPE_UPDATE, entityRecord.getValuesMap(), updateMap);

        TriggerService triggerService = pluginService.getTriggerService();
        //执行触发器
        if (triggerService != null) {
            TriggerLock triggerLock = triggerService.getTriggerLock();
            triggerLock.setUpdateDataCache(updateMap);
            triggerLock.setSourceDataCache(entityRecord.getValuesMap());
            triggerService.executeTrigger(TriggerWhenEnum.UPDATE, record.id(), triggerLock);
        }
        return entityRecord;
    }


    /**
     * 数据删除
     *
     * @param recordIds   数据ID集合
     * @param cascades    关联实体
     * @param deletedWith 删除原因
     * @return
     */
    public int delete(List<String> recordIds, List<Cascade> cascades, String deletedWith) {
        if (recordIds == null || recordIds.size() == 0) {
            throw new ServiceException("参数异常！");
        }
        //统计删除成功数量
        int successCount = 0;
        //统计失败数量
        int failCount = 0;
        for (String id : recordIds) {
            ID recordId = ID.valueOf(id);
            List<EntityRecord> entityRecords = queryCascadeRecordList(recordId, cascades);
            int status = delete(recordId, deletedWith);
            successCount += status == 1 ? 1 : 0;
            failCount += status == -1 ? 1 : 0;
            for (EntityRecord entityRecord : entityRecords) {
                try{
                    status = delete(entityRecord.id(), "级联删除");
                    successCount += status == 1 ? 1 : 0;
                }catch (Exception e){
                    log.error("级联删除失败",e);
                    failCount += 1;
                }
            }
        }
        if (recordIds.size() == failCount) {
            throw new ServiceException("当前登录用户权限不足！");
        }
        return successCount;
    }

    public boolean delete(ID recordId) {
        return delete(recordId, "手动删除") == 1;
    }

    /**
     * 数据删除
     *
     * @param recordId    数据ID
     * @param deletedWith 删除原因
     * @return 返回状态码，方便统计  成功：1  异常(用户没有权限)：-1  失败：0
     */
    @Transactional(propagation = Propagation.NESTED)
    @CrudAspectAnnotation(DeleteAspectService.class)
    public int delete(ID recordId, String deletedWith) {
        EntityRecord entityRecord = super.queryRecordById(recordId);
        if (!callerContext.checkDeleteRight(entityRecord)) {
            return -1;
        }
        Entity entity = entityRecord.getEntity();

        //校验审核删除
        approvalService.checkApprovalDelRight(entityRecord);

        //删除操作需要在删除之前执行触发器，否则数据删除后业务逻辑无法执行
        executeDeleteTrigger(recordId);

        super.deleteRecord(recordId);

        //删除的关联实体Id集合
        List<String> deletedIdList = new ArrayList<>();
        //级联删除明细数据
        if (entity.getDetailEntitySet() != null) {
            entity.getDetailEntitySet().forEach(detailEntity -> {
                String filter = String.format("%s = '%s'", detailEntity.getMainDetailField().getName(), recordId.getId());
                List<EntityRecord> entityRecords = super.queryListRecord(detailEntity.getName(), filter, null, null, null, detailEntity.getIdField().getName());
                for (EntityRecord record : entityRecords) {
                    //删除操作需要在删除之前执行触发器，否则数据删除后业务逻辑无法执行
                    executeDeleteTrigger(record.id());
                    super.deleteRecord(record.id());
                }
                deletedIdList.addAll(entityRecords.stream().map(EntityRecord::id).map(ID::getId).collect(Collectors.toList()));
            });
        }
        //数据加入回收站
        insertRecycleBin(recordId, entityRecord.getName() == null ? recordId.getId() : entityRecord.getName(), deletedIdList, deletedWith);

        return 1;
    }


    /**
     * 获取实体字段
     * 不包含引用，多引用字段,Id字段
     *
     * @param entityCode     实体Code
     * @param queryReference 是否查询引用实体的字段（单引用）
     * @param queryReserved  是否查询系统字段
     * @param firstReference 是否查询一层引用（不查引用的子字段）
     * @return
     */
    public List<Map<String, Object>> queryEntityFields(int entityCode, boolean queryReference, boolean queryReserved, boolean firstReference) {
        return queryEntityFields(entityCode,queryReference,queryReserved,firstReference,false,false);
    }

    /**
     * 获取实体字段
     * 不包含引用，多引用字段,Id字段
     *
     * @param entityCode     实体Code
     * @param queryReference 是否查询引用实体的字段（单引用）
     * @param queryReserved  是否查询系统字段
     * @param firstReference 是否查询一层引用（不查引用的子字段）
     * @param queryReferenceList 是否查询多引用
     * @param queryAnyReference 是否查询任意引用
     * @return
     */
    public List<Map<String, Object>> queryEntityFields(int entityCode, boolean queryReference, boolean queryReserved, boolean firstReference, boolean queryReferenceList, boolean queryAnyReference) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        Entity entity = pm.getMetadataManager().getEntity(entityCode);
        ArrayList<Field> referenceFields = new ArrayList<>();
        entity.getSortedFieldSet().forEach(field -> {

            if ( (!queryReserved && field.getType() == FieldTypes.PRIMARYKEY)) {
                return;
            }
            //是否查询任意引用
            if(!queryAnyReference && field.getType() == FieldTypes.ANYREFERENCE ){
                return;
            }

            //是否查询多引用
            if(!queryReferenceList && field.getType() == FieldTypes.REFERENCELIST ){
                return;
            }
            //校验是否查询系统字段
            if (!queryReserved && (ReservedFields.isReservedField(entity.getName(), field.getName()) || field.isMainDetailFieldFlag())) {
                if (queryReference) {
                    resultList.add(EntityHelper.field2Map(field));
                }
                return;
            }
            if (field.getType() == FieldTypes.REFERENCE) {
                //是否显示当前实体类引用字段
                if (firstReference) {
                    resultList.add(EntityHelper.field2Map(field));
                }

                if (queryReference) {
                    referenceFields.add(field);
                }
                return;
            }
            Map<String, Object> map = EntityHelper.field2Map(field);
            resultList.add(map);
            //字段多状态数据
            entityManagerService.putFieldOptionData(field,map);
        });

        //获取引用实体字段
        if (queryReference) {
            referenceFields.forEach(field -> {
                Entity referEntity = field.getReferTo().iterator().next();
                referEntity.getFieldSet().forEach(referEntityField -> {
                    if (referEntityField.getType() == FieldTypes.REFERENCELIST
                            || referEntityField.getType() == FieldTypes.PRIMARYKEY || referEntityField.getType() == FieldTypes.REFERENCE) {
                        return;
                    }
                    //是否查询任意引用
                    if(!queryAnyReference && field.getType() == FieldTypes.ANYREFERENCE ){
                        return;
                    }
                    if (!queryReserved && ReservedFields.isReservedField(referEntity.getName(), referEntityField.getName())) {
                        return;
                    }
                    Map<String, Object> map = EntityHelper.field2Map(referEntityField, field);
                    resultList.add(map);
                    entityManagerService.putFieldOptionData(field,map);
                });
            });
        }

        return resultList;
    }



    /**
     * 按树形结构查询出实体数据
     * @param entityName 实体名称
     * @param parentFieldName 父级Id字段
     * @return
     */
    public List<Map<String, Object>> queryRecordTree(String entityName, String parentFieldName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if(!entity.containsField(parentFieldName)){
            throw new ServiceException("字段不存在！");
        }
        Field field = entity.getField(parentFieldName);
        if(!field.getType().equals(FieldTypes.REFERENCE) || !field.getReferTo().iterator().next().equals(entity)){
            throw new ServiceException("字段类型异常！");
        }
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(entityName);
        querySchema.setSelectFields(entity.getFieldSet().stream().map(Field::getName).collect(Collectors.joining(",")));
        List<Map<String, Object>> dataList = this.queryListMap(querySchema, null);
        if(CollUtil.isEmpty(dataList)){
            return new ArrayList<>();
        }
        String idFieldName = entity.getIdField().getName();
        String labelFieldName = entity.getNameField() != null ? entity.getNameField().getName() : idFieldName;

        //格式化成返回的节点格式
        List<Map<String, Object>> nodeList = dataList.stream().map(map -> {
            Map<String, Object> node = new HashMap<>();
            node.put("id",map.get(idFieldName));
            node.put("label",map.get(labelFieldName));
            node.put("partnerId",map.get(parentFieldName));
            return node;
        }).collect(Collectors.toList());

        //根据父级id字段分组
        Map<ID, List<Map<String, Object>>> nodeMap = nodeList.stream().filter(map -> map.get("partnerId") != null)
                .collect(Collectors.groupingBy(map -> ((IDName) map.get("partnerId")).getId()));

        //填充children
        nodeList.forEach(map ->{
            ID id = (ID) map.get("id");
            if(nodeMap.containsKey(id)){
                map.put("children",nodeMap.get(id));
            }
        });

        //返回顶级节点
        return nodeList.stream().filter(map -> map.get("partnerId") == null).collect(Collectors.toList());
    }

    /**
     * 自定义按树形结构查询出实体数据
     * @param entityName 实体名称
     * @param parentFieldName 父级Id字段
     * @param filter 过滤条件
     * @return
     */
    public List<Map<String, Object>> queryRecordTree(String entityName, String parentFieldName,String filter) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if(!entity.containsField(parentFieldName)){
            throw new ServiceException("字段不存在！");
        }
        Field field = entity.getField(parentFieldName);
        if(!field.getType().equals(FieldTypes.REFERENCE) || !field.getReferTo().iterator().next().equals(entity)){
            throw new ServiceException("字段类型异常！");
        }
        QuerySchema querySchema = new QuerySchema();
        //判断是否有过滤条件
        if (StringUtils.isNotBlank(filter)){
            querySchema.setFilter(filter);
        }
        querySchema.setMainEntity(entityName);
        querySchema.setSelectFields(entity.getFieldSet().stream().map(Field::getName).collect(Collectors.joining(",")));
        List<Map<String, Object>> dataList = this.queryListMap(querySchema, null);
        if(CollUtil.isEmpty(dataList)){
            return new ArrayList<>();
        }
        String idFieldName = entity.getIdField().getName();
        String labelFieldName = entity.getNameField() != null ? entity.getNameField().getName() : idFieldName;

        //格式化成返回的节点格式
        List<Map<String, Object>> nodeList = dataList.stream().map(map -> {
            Map<String, Object> node = new HashMap<>();
            node.put("id",map.get(idFieldName));
            node.put("label",map.get(labelFieldName));
            node.put("partnerId",map.get(parentFieldName));
            return node;
        }).collect(Collectors.toList());

        // 收集所有存在的节点ID
        Set<ID> existingIds = nodeList.stream()
                .map(node -> (ID) node.get("id"))
                .collect(Collectors.toSet());

        // 分组时保留父节点不存在的节点（用于后续顶级节点判断）
        Map<ID, List<Map<String, Object>>> nodeMap = nodeList.stream()
                .filter(map -> map.get("partnerId") != null)
                .collect(Collectors.groupingBy(map -> ((IDName) map.get("partnerId")).getId()));

        // 填充children
        nodeList.forEach(map -> {
            ID id = (ID) map.get("id");
            if (nodeMap.containsKey(id)) {
                map.put("children", nodeMap.get(id));
            }
        });

        return nodeList.stream()
                .filter(map -> {
                    Object partnerId = map.get("partnerId");
                    // 1. 原始父节点为null
                    if (partnerId == null) {
                        return true;
                    }
                    // 2. 父节点ID不在当前查询结果中（被过滤）
                    ID parentId = ((IDName) partnerId).getId();
                    return !existingIds.contains(parentId);
                })
                .collect(Collectors.toList());
    }

    /**
     *  tree懒加载
     * @param entityName
     * @param parentFieldName
     * @param filter
     * @return
     */
    public List<Map<String, Object>> queryRecordTreeLazyLoading(String entityName, String parentFieldName,String filter) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if(!entity.containsField(parentFieldName)){
            throw new ServiceException("字段不存在！");
        }
        Field field = entity.getField(parentFieldName);
        if(!field.getType().equals(FieldTypes.REFERENCE) || !field.getReferTo().iterator().next().equals(entity)){
            throw new ServiceException("字段类型异常！");
        }
        QuerySchema querySchema = new QuerySchema();
        //判断是否有过滤条件
        if (StringUtils.isBlank(filter)){
            if (SystemPermissionService.SYSTEM_UNIT.equals(entityName)){
                //权限过滤
                try {
                    Boolean result = systemPermissionService.maximumAuthority(SystemPermissionService.UNIT_ALL_DATA);
                    if (!result){//查询本部门及以下
                        String unitPermissionsFilterSql = systemPermissionService.unitPermissionsFilterSql();
                        if (StringUtils.isNotBlank(unitPermissionsFilterSql)){
                            filter=unitPermissionsFilterSql;
                        }
                    }else{
                        filter=parentFieldName+" is null";
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        }

        querySchema.setFilter(filter);
        querySchema.setMainEntity(entityName);
        querySchema.setSelectFields(entity.getFieldSet().stream().map(Field::getName).collect(Collectors.joining(",")));
        List<Map<String, Object>> dataList = this.queryListMap(querySchema, null);
        if(CollUtil.isEmpty(dataList)){
            return new ArrayList<>();
        }
        String idFieldName = entity.getIdField().getName();
        String labelFieldName = entity.getNameField() != null ? entity.getNameField().getName() : idFieldName;

        //格式化成返回的节点格式
        List<Map<String, Object>> nodeList = dataList.stream().map(map -> {
            Map<String, Object> node = new HashMap<>();
            node.put("id",map.get(idFieldName));
            node.put("label",map.get(labelFieldName));
            node.put("partnerId",map.get(parentFieldName));
            node.put("children",new ArrayList<>());
            node.put("leaf", false);
            return node;
        }).collect(Collectors.toList());
        return nodeList;
    }


    /**
     * 获取实体字段
     * 不包含引用，多引用字段,Id字段
     *
     * @param entityCode     实体Code
     * @return
     */
    public List<Map<String, Object>> queryEntityListableFields(int entityCode) {
        Entity entity = pm.getMetadataManager().getEntity(entityCode);
        return queryEntityListableFields(entity, "", "", 0);
    }


    /**
     * 获取实体字段
     * 不包含引用，多引用字段,Id字段
     *
     * @param entity      实体
     * @param prefixLabel 前缀
     * @param prefixName  名称前缀
     * @param lv          查询层级
     * @return 字段map
     */
    private List<Map<String, Object>> queryEntityListableFields(Entity entity, String prefixLabel, String prefixName, int lv) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        ArrayList<Field> referenceFields = new ArrayList<>();
        boolean hasMetadataRSFlag = I18nHelper.hasMetadataRS(callerContext.getLanguage());
        entity.getSortedFieldSet().forEach(field -> {
            if (field.getType() == FieldTypes.ANYREFERENCE
                    || field.getType() == FieldTypes.PRIMARYKEY) {
                return;
            }
            //校验是否可以展示
            if (!ReservedFields.isListableField(entity.getName(), field.getName())) {
                return;
            }
            //保存下引用字段备用
            if (field.getType() == FieldTypes.REFERENCE) {
                referenceFields.add(field);
            }
            Map<String, Object> map = EntityHelper.field2Map(field);
            map.put(EntityHelper.FIELD_NAME, prefixName + map.get(EntityHelper.FIELD_NAME));
            
            // 处理字段label多语言翻译
            String fieldLabel = field.getLabel();
            if (hasMetadataRSFlag) {
                String rsLabel = I18nHelper.getFieldLabel(callerContext.getLanguage(), field);
                if (StringUtils.isNotBlank(rsLabel)) {
                    fieldLabel = rsLabel;
                }
            }
            
            map.put(EntityHelper.FIELD_LABEL, prefixLabel + fieldLabel);
            resultList.add(map);
            //字段多状态数据
            entityManagerService.putFieldOptionData(field,map);
        });
        
        //限制只查询两级引用字段
        if(lv < 2){
            //获取引用实体字段
            referenceFields.forEach(field -> {
                // 处理字段label多语言翻译
                String fieldLabel = field.getLabel();
                if (hasMetadataRSFlag) {
                    String rsLabel = I18nHelper.getFieldLabel(callerContext.getLanguage(), field);
                    if (StringUtils.isNotBlank(rsLabel)) {
                        fieldLabel = rsLabel;
                    }
                }
                
                Entity referEntity = field.getReferTo().iterator().next();
                List<Map<String, Object>> listable = queryEntityListableFields(referEntity, prefixLabel + fieldLabel + ".", prefixName + field.getName() + ".", lv + 1);
                resultList.addAll(listable);
            });
        }
        return resultList;
    }




    /**
     * 保存接口，object转map
     */
    public FormQueryResult saveRecord(String entityName, String recordId, Object data) {
        return saveRecord(entityName, recordId, JsonHelper.writeObjectAsMap(data));
    }

    /**
     * 适用于前端端
     * 保存或更新记录（map）
     *
     * @param entityName 实体名称
     * @param recordId   数据Id
     * @param dataMap    需要修改的数据
     * @return
     */
    @Transactional(propagation = Propagation.NESTED)
    public FormQueryResult saveRecordAndStartProcess(String entityName, String recordId, String approvalConfigId, Map<String, Object> dataMap) {
        FormQueryResult formQueryResult = saveRecord(entityName, recordId, dataMap);
        if(pluginService.getMetaRelatedService() == null){
            AssertHelper.isNotNull(pluginService, "复杂工作流插件未找到！");
        }
        pluginService.getMetaRelatedService().startRelatedProcess(ID.valueOf(approvalConfigId),formQueryResult.getFormData().id());
        return formQueryResult;
    }

    /**
     * 适用于前端端
     * 保存或更新记录（map）
     *
     * @param entityName 实体名称
     * @param recordId   数据Id
     * @param dataMap    需要修改的数据
     * @return
     */
    @Transactional(propagation = Propagation.NESTED)
    @CrudAspectAnnotation(SaveAspectService.class)
    public FormQueryResult saveRecord(String entityName, String recordId, Map<String, Object> dataMap) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        final boolean isCreated = StringUtils.isBlank(recordId);

        //清洗新建或编辑时不允许修改的字段
        entity.getFieldSet().stream().forEach(field -> {
            if (!field.isIdFieldFlag() && ((isCreated && !field.isCreatable()) || (!isCreated && !field.isUpdatable()))) {
                dataMap.remove(field.getName());
            }
        });


        //主实体数据保存
        EntityRecord entityRecord = newRecord(entityName);
        EntityHelper.formatFieldValue(entityRecord, dataMap);
        if (!isCreated) {
            entityRecord.setFieldValue(entity.getIdField().getName(), ID.valueOf(recordId));
            update(entityRecord);
        } else {
            recordId = create(entityRecord).toString();
        }

        //明细实体保存
        for (Entity detailEntity : entity.getDetailEntitySet()) {
            if (!dataMap.containsKey(detailEntity.getName())) {
                continue;
            }

            String idFieldName = detailEntity.getIdField().getName();

            String filter = String.format(" [%s] = :entityId ", detailEntity.getMainDetailField().getName());
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("entityId", recordId);

            List<EntityRecord> recordList = queryListRecord(detailEntity.getName(), filter, paramMap, null, null, idFieldName);
            List<Map<String, Object>> detailList = (List<Map<String, Object>>) dataMap.get(detailEntity.getName());
            setDisplayOrder(detailEntity,detailList);
            for (Map<String, Object> detail : detailList) {
                detail.put(detailEntity.getMainDetailField().getName(), recordId);
                saveRecord(detailEntity.getName(), (String) detail.get(idFieldName), detail);
            }
            List<String> idList = detailList.stream().map(detail -> (String) detail.get(idFieldName)).collect(Collectors.toList());
            for (EntityRecord record : recordList) {
                if (!idList.contains(record.getFieldValue(idFieldName))) {
                    delete(record.getFieldValue(idFieldName));
                }
            }
        }

        FormQueryResult formQueryResult = new FormQueryResult(null, null, queryRecordById(ID.valueOf(recordId)), null, null);
        return formQueryResult;
    }



    /**
     * 数据分配
     *
     * @param toUserId  分配给谁
     * @param recordIds 数据ID集合
     * @param cascades  关联实体
     * @return
     */
    public int assignRecord(ID toUserId, List<String> recordIds, List<Cascade> cascades) {
        if (recordIds == null || recordIds.size() == 0 || toUserId == null) {
            throw new ServiceException("参数异常！");
        }
        EntityRecord toUser = queryRecordById(toUserId, "departmentId");
        ID toDepartmentId = toUser.getFieldValue("departmentId");

        //统计分配成功数量
        int successCount = 0;
        //统计失败数量
        int failCount = 0;
        for (String id : recordIds) {
            ID recordId = ID.valueOf(id);
            int status = assignRecord(recordId, toUserId, toDepartmentId);
            successCount += status == 1 ? 1 : 0;
            failCount += status == -1 ? 1 : 0;
            List<EntityRecord> entityRecords = queryCascadeRecordList(recordId, cascades);
            for (EntityRecord entityRecord : entityRecords) {
                status = assignRecord(entityRecord.id(), toUserId, toDepartmentId);
                successCount += status == 1 ? 1 : 0;
            }
        }
        if (recordIds.size() == failCount) {
            throw new ServiceException("当前登录用户权限不足！");
        }

        return successCount;
    }


    /**
     * 数据分配
     *
     * @param recordId     数据ID
     * @param toUserId     分配用户
     * @param toDepartment 分配用户部门
     * @return 返回状态码，方便统计  成功：1  异常(用户没有权限)：-1  失败(负责人没变)：0
     */
    @Transactional(propagation = Propagation.NESTED)
    @CrudAspectAnnotation(AssertionError.class)
    public int assignRecord(ID recordId, ID toUserId, ID toDepartment) {
        Entity entity = pm.getMetadataManager().getEntity(recordId.getEntityCode());
        if (!entity.containsField(CommonFields.ownerUser)) {
            throw new ServiceException("当前实体没有负责人字段！");
        }
        EntityRecord entityRecord = queryById(recordId, CommonFields.ownerUser, CommonFields.ownerDepartment);
        Map<String, Object> oldValuesMap = entityRecord.getValuesMap();
        ID ownerUser = entityRecord.getFieldValue(CommonFields.ownerUser);
        if (!callerContext.checkAssignRight(entityRecord)) {
            return -1;
        }
        if (!ownerUser.equals(toUserId)) {
            entityRecord.setFieldValue(entity.getIdField().getName(), recordId);
            entityRecord.setFieldValue(CommonFields.ownerUser, toUserId);
            entityRecord.setFieldValue(CommonFields.ownerDepartment, toDepartment);
            Boolean update = pm.update(entityRecord);
            //发送通知
            notificationService.addAssignNotification(recordId, callerContext.getCallerID(), ownerUser, toUserId);
            //历史记录
            revisionHistoryService.recordHistory(recordId, RevisionHistoryService.REVISION_TYPE_ALLOCATION, oldValuesMap, entityRecord.getValuesMap());
            //执行触发器
            TriggerService triggerService = pluginService.getTriggerService();
            if (triggerService != null)
                triggerService.executeTrigger(TriggerWhenEnum.ASSIGN, recordId, triggerService.getTriggerLock());
            return 1;
        }
        return 0;
    }

    /**
     * 数据拷贝
     *
     * @param recordIds
     * @param cascades
     * @param skipDuplicationCheck
     */
    @Transactional
    public List<ID> cloneRecord(List<String> recordIds, List<Cascade> cascades, boolean skipDuplicationCheck) {

        List<ID> saveIdList = new ArrayList<>();


        //级联复制对象处理
        cascades = cascades == null ? new ArrayList<>():cascades.stream()
                .filter(cascade -> StringUtils.isNotBlank(cascade.getFieldName())).collect(Collectors.toList());

        //主实体引用的实体
        List<Cascade> referenceList = cascades.stream().filter(cascade -> !cascade.getIsReferenced()).collect(Collectors.toList());
        //引用主实体的实体
        List<Cascade> referencedList = cascades.stream().filter(Cascade::getIsReferenced).collect(Collectors.toList());


        for (String recordId : recordIds) {
            EntityRecord record = queryById(ID.valueOf(recordId));

            //先保存主实体引用的实体记录
            for (Cascade cascade : referenceList) {
                ID cascadeRecordId = record.getFieldValue(cascade.getFieldName());
                if(cascadeRecordId == null){
                    continue;
                }
                EntityRecord cascadeRecord = queryById(cascadeRecordId);
                ID cascadeId = super.cloneRecord(cascadeRecord, skipDuplicationCheck);
                //更新主实体引用字段的值
                record.setFieldValue(cascade.getFieldName(),cascadeId);
            }

            //保存主实体记录获取新的Id
            ID newRecordId = super.cloneRecord(record, skipDuplicationCheck);
            saveIdList.add(newRecordId);
            //保存主实体的明细数据
            Entity entity = pm.getMetadataManager().getEntity(newRecordId.getEntityCode());
            entity.getDetailEntitySet().forEach(detail -> {
                String filter = String.format("%s = '%s'", detail.getMainDetailField().getName(), recordId);
                List<EntityRecord> entityRecords = queryListRecord(detail.getName(), filter, null, null, null);
                if(entityRecords != null){
                    for (EntityRecord entityRecord : entityRecords) {
                        entityRecord.setFieldValue(detail.getMainDetailField().getName(),newRecordId);
                        super.cloneRecord(entityRecord, skipDuplicationCheck);
                    }
                }
            });

            //保存引用主实体的记录
            for (Cascade cascade : referencedList) {
                String filter = String.format("%s = '%s'", cascade.getFieldName(), recordId);
                List<EntityRecord> entityRecords = queryListRecord(cascade.getEntityName(), filter, null, null, null);
                if(entityRecords == null){
                    continue;
                }
                for (EntityRecord entityRecord : entityRecords) {
                    entityRecord.setFieldValue(cascade.getFieldName(),newRecordId);
                    super.cloneRecord(entityRecord, skipDuplicationCheck);
                }
            }

        }
        return saveIdList;
    }

    /**
     * 获取级联对象
     *
     * @param recordId
     * @param cascades
     * @return
     */
    public List<EntityRecord> queryCascadeRecordList(ID recordId, List<Cascade> cascades) {
        List<EntityRecord> recordList = new ArrayList<>();
        ID recordID = ID.valueOf(recordId);
        int entityCode = recordID.getEntityCode();
        Entity entity = pm.getMetadataManager().getEntity(entityCode);

        cascades.forEach(cascade -> {
            if (StringUtils.isBlank(cascade.getFieldName())) {
                EntityRecord entityRecord = newRecord(entity.getName());
                entityRecord.setFieldValue(entity.getIdField().getName(), recordID);
                recordList.add(entityRecord);
            } else if (!cascade.getIsReferenced()) {
                EntityRecord entityRecord = queryById(recordID, cascade.getFieldName());
                if(entityRecord == null){
                    return;
                }
                ID cascadeRecordId = entityRecord.getFieldValue(cascade.getFieldName());
                if(cascadeRecordId == null){
                    return;
                }
                Entity cascadeEntity = pm.getMetadataManager().getEntity(cascadeRecordId.getEntityCode());
                EntityRecord cascadeRecord = newRecord(cascadeEntity.getName());
                cascadeRecord.setFieldValue(cascadeEntity.getIdField().getName(), cascadeRecordId);
                recordList.add(cascadeRecord);
            } else {
                Entity cascadeEntity = pm.getMetadataManager().getEntity(cascade.getEntityName());
                String filter = String.format("%s = '%s'", cascade.getFieldName(), recordId);
                List<EntityRecord> entityRecords = queryListRecord(cascade.getEntityName(), filter, null, null, null, cascadeEntity.getIdField().getName());
                if(entityRecords == null){
                    return;
                }
                recordList.addAll(entityRecords);
            }
        });
        return recordList;
    }

    /**
     * 通过ID查询记录
     *
     * @param recordId   数据Id
     * @param fieldNames 需要查询的字段
     * @return
     */
    public EntityRecord queryById(ID recordId, String... fieldNames) {
        Entity entity = pm.getMetadataManager().getEntity(recordId.getEntityCode());
        RecordQuery recordQuery = pm.createRecordQuery();

        String filter = String.format(" [%s] = :entityId ",entity.getIdField().getName());
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("entityId", recordId);

        if (ArrayUtil.isNotEmpty(fieldNames)) {
            fieldNames = MetadataHelper.addOwnerFields(entity,fieldNames);
        }
        EntityRecord entityRecord = recordQuery.queryOne(entity.getName(), filter, paramMap, null, fieldNames);
        if (entityRecord == null) {
            return null;
        }
        entityRecord.setFieldValue(entity.getIdField().getName(), recordId);

        if (!callerContext.checkQueryRight(entityRecord)) {
            throw new ServiceException("当前登录用户没有权限！");
        }
        return entityRecord;
    }


    /**
     * 查询记录详情（map）
     * @param recordId 记录id
     * @param fieldNames 查询字段
     * @return
     */
    public Map<String, Object> queryMapById(ID recordId,String... fieldNames) {
        return queryMapById(recordId,null,fieldNames);
    }
    public Map<String, Object> queryMapById(ID recordId,QueryRecordParams queryRecordParams, String... fieldNames) {
        Entity entity = pm.getMetadataManager().getEntity(recordId.getEntityCode());
        queryRecordParams = queryRecordParams == null ? new QueryRecordParams() : queryRecordParams;
        Map<String, Object> resultMap = super.queryMapById(recordId, fieldNames);
        if(resultMap == null){
            return null;
        }
        //格式化成EntityRecord去鉴权
        EntityRecord entityRecord = newRecord(entity.getName());
        if (entity.isAuthorizable()) {
            entityRecord.setFieldValue(CommonFields.ownerUser, ((IDName) resultMap.get(CommonFields.ownerUser)).getId());
            entityRecord.setFieldValue(CommonFields.ownerDepartment, ((IDName) resultMap.get(CommonFields.ownerDepartment)).getId());
        }
        if (resultMap.get(CommonFields.approvalStatus) != null) {
            entityRecord.setFieldValue(CommonFields.approvalStatus,((OptionModel)resultMap.get(CommonFields.approvalStatus)).getValue());
        }
        if(entity.isDetailEntityFlag()){
            entityRecord.setFieldValue(entity.getMainDetailField().getName(),((IDName) resultMap.get(entity.getMainDetailField().getName())).getId());
        }
        //实体没有ID,导致鉴权报错
        entityRecord.setFieldValue(entity.getIdField().getName(), recordId);
        if (!callerContext.checkQueryRight(entityRecord)) {
            throw new ServiceException("当前登录用户没有权限！");
        }
        DataQuery dataQuery = pm.createDataQuery();
        //明细数据填充
        queryRecordParams.getQueryDetailList(entity).forEach(queryDetail -> {
            Entity detailEntity = pm.getMetadataManager().getEntity(queryDetail.getEntityName());
            QuerySchema detailQuerySchema = new QuerySchema();
            detailQuerySchema.setMainEntity(detailEntity.getName());
            detailQuerySchema.setSelectFields(queryDetail.getQueryFields(detailEntity));
            detailQuerySchema.setFilter(String.format("%s = '%s'", detailEntity.getMainDetailField().getName(), recordId.getId()));
            if(queryDetail.getQuerySort() != null){
                detailQuerySchema.setSort(queryDetail.getQuerySort());
            }
            List<Map<String, Object>> queryData = dataQuery.query(detailQuerySchema, null);
            sortDetailRecordList(detailEntity.getName(), queryData);
            resultMap.put(detailEntity.getName(), queryData);
        });
        return resultMap;
    }


    @Transactional
    public <T extends BasePojo> List<T> queryListPojo(Class<T> pojoClass, String entityName, String filter,
                                                      Map<String, Object> paramMap, String sort, Pagination pagination,
                                                      String... fieldNames) throws IllegalAccessException, InstantiationException {
        RecordQuery recordQuery = pm.createRecordQuery();
        List<EntityRecord> recordList = recordQuery.query(entityName, filter, paramMap, sort, pagination, fieldNames);
        List<T> pojoList = new ArrayList<>();
        for (EntityRecord record : recordList) {
            T pojo = pojoClass.newInstance();
            pojo.setEntityRecord(record);
            pojoList.add(pojo);
        }
        return pojoList;
    }

    public List<Map<String, Object>> queryListMap(QuerySchema querySchema, Pagination pagination) {
        Entity entity = pm.getMetadataManager().getEntity(querySchema.getMainEntity());
        Field idField = entity.getIdField();
        if (!MetadataHelper.containsIdField(querySchema, idField)) { //在查询字段中补充id字段！！
            querySchema.setSelectFields(idField.getName() + ", " + querySchema.getSelectFields());
        }
        //在查询字段中补充审批状态
        if(entity.containsField(CommonFields.approvalStatus) && !MetadataHelper.containsIdField(querySchema, entity.getField(CommonFields.approvalStatus))){
            querySchema.setSelectFields(CommonFields.approvalStatus + ", " + querySchema.getSelectFields());
        }

        //增加权限过滤sql
        String existingFilter = querySchema.getFilter();
        String joinFilter = addRightFilter(entity, existingFilter);

        querySchema.setFilter(joinFilter);
        DataQuery dataQuery = pm.createDataQuery();
        return dataQuery.query(querySchema, pagination);
    }

    private String addRightFilter(Entity entity, String existingFilter) {
        //数据读取权限
        String readRightFilter = rightManager.getReadRightFilter(entity.getEntityCode());
        //共享权限查询
        String shareRightFilter = shareAccessService.getShareReadRightFilter(entity.getEntityCode(), entity.getIdField());

        return FilterHelper.joinQueryFilters(existingFilter, readRightFilter, shareRightFilter);
    }


    public List<Map<String, Object>> groupTreeQuery(GroupQueryRequestBody groupQuery) {
        Entity entity = EntityHelper.getEntity(groupQuery.getEntityName());
        if (groupQuery.getFilterList() == null) {
            groupQuery.setFilterList(new ArrayList<>());
        }
        List<String> filterList = groupQuery.getFilterList().stream().map(filter -> FilterHelper.toFilter(filter)).collect(Collectors.toList());
        if (StringUtils.isNotBlank(groupQuery.getFilterEasySql())) {
            filterList.add(groupQuery.getFilterEasySql());
        }
        String filter = addRightFilter(entity, FilterHelper.joinFilters(FilterHelper.AND, filterList.toArray(new String[filterList.size()])));

        String groupField = groupQuery.getGroupField();
        Field field = entity.getField(groupField);
        //时间格式单独查询
        if(field.getType() == FieldTypes.DATE || field.getType() == FieldTypes.DATETIME){
            //时间类型需要分成年、月、日三级返回，手写sql查询分组
            //TODO 该sql需要适配pgsql和达梦
            StringBuffer easySql =new StringBuffer("SELECT YEAR(").append(groupField).append(") AS year_group, MONTH(").append(groupField)
                    .append(") AS month_group, DAY(").append(groupField).append(") AS day_group FROM ").append(entity.getName());
            if(filter != null && !filter.trim().isEmpty()){
                easySql.append(" WHERE ").append(filter);
            }
            easySql.append(" GROUP BY YEAR(").append(groupField).append("), MONTH(").append(groupField)
                    .append("), DAY(").append(groupField).append(");");
            SelectStatement selectStatement = QueryHelper.cretedQueryHelper().compileEasySql(pm.getMetadataManager(), easySql.toString());
            String sql = selectStatement.toString();
            List<Map<String, Object>> maps = super.queryListBySql(sql);

            List<Map<String, Object>> subNodeList = new ArrayList<>();
            if(maps == null || maps.isEmpty()){
                return subNodeList;
            }
            // 年份
            Map<String, List<Map<String, Object>>> yearGroup = maps.stream().filter(map -> map.get("year_group") != null)
                    .collect(Collectors.groupingBy(map -> map.get("year_group").toString()));
            for (String yearGroupKey : yearGroup.keySet()) {
                Map<String, Object> node = new HashMap<>();
                node.put("label",yearGroupKey+"年");
                String filterSql = String.format(" YEAR(%s) = '%s' ",groupField,yearGroupKey);
                node.put("filterSql",FilterHelper.joinFilters(FilterHelper.AND, groupQuery.getFilterEasySql(), filterSql));
                List<Map<String, Object>> monthList = new ArrayList<>();
                node.put("children",monthList);
                subNodeList.add(node);
                // 月份
                Map<String, List<Map<String, Object>>> monthGroup = yearGroup.get(yearGroupKey).stream().collect(Collectors.groupingBy(map -> map.get("month_group").toString()));
                for (String monthGroupKey : monthGroup.keySet()) {
                    Map<String, Object> monthNode = new HashMap<>();
                    monthNode.put("label",monthGroupKey+"月");
                    String monthFilterSql = String.format(" MONTH(%s) = '%s' ",groupField,monthGroupKey);
                    monthNode.put("filterSql",FilterHelper.joinFilters(FilterHelper.AND, groupQuery.getFilterEasySql(), filterSql,monthFilterSql));
                    List<Map<String, Object>> dayNodeList = new ArrayList<>();
                    monthNode.put("children",dayNodeList);
                    monthList.add(monthNode);
                    // 日
                    monthGroup.get(monthGroupKey).forEach(dayMap -> {
                        String day = dayMap.get("day_group").toString();
                        Map<String, Object> dayNode = new HashMap<>();
                        dayNode.put("label",day+"日");
                        String dayFilterSql = String.format(" DAY(%s) = '%s' ",groupField,day);
                        dayNode.put("filterSql",FilterHelper.joinFilters(FilterHelper.AND, groupQuery.getFilterEasySql(), filterSql,monthFilterSql,dayFilterSql));
                        dayNodeList.add(dayNode);
                    });
                }
            }

            return subNodeList;

        }

        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(entity.getName());
        querySchema.setFilter(filter);
        querySchema.setSelectFields(groupField);
        querySchema.setGroupBy(groupField);
        List<Map<String, Object>> maps = super.queryListMap(querySchema, new Pagination(1, 100));
        if (maps == null) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> subNodeList = maps.stream().map(obj -> {
            Map<String, Object> node = new HashMap<>();
            //整理每个分组项的筛选sql
            String filterSql;
            Object label;
            if (obj.get(groupField) == null) {
                filterSql = String.format(" %s IS NULL ", groupField);
                label = obj.get(groupField);
            } else {
                String filterValue;
                if (field.getType() == FieldTypes.REFERENCE) {
                    IDName idName = (IDName) obj.get(groupField);
                    filterValue = idName.getId().getId();
                    label = idName.getName();
                } else if (field.getType() == FieldTypes.AREASELECT) {
                    filterValue = String.join(",", ((List<String>) obj.get(groupField))) + ",";
                    label = String.join("-", ((List<String>) obj.get(groupField)));
                } else if (field.getType() == FieldTypes.OPTION) {
                    OptionModel optionModel = (OptionModel) obj.get(groupField);
                    filterValue = optionModel.getValue().toString();
                    label = optionModel.getLabel();
                } else if(field.getType() == FieldTypes.BOOLEAN){
                    filterValue = obj.get(groupField).toString();
                    label = (obj.get(groupField) != null && (boolean)obj.get(groupField))?"是":"否";
                } else {
                    filterValue = obj.get(groupField).toString();
                    label = obj.get(groupField);
                }
                if(field.getType() == FieldTypes.BOOLEAN){
                    filterSql = String.format(" %s = %s", groupField, filterValue);
                }else{
                    filterSql = String.format(" %s = '%s'", groupField, filterValue);
                }
            }
            node.put("label", label);
            node.put("filterSql", FilterHelper.joinFilters(FilterHelper.AND, groupQuery.getFilterEasySql(), filterSql));
            return node;
        }).collect(Collectors.toList());

        return subNodeList;

    }

    public ListQueryResult getDataLiveViewAndData(String entityName) throws InstantiationException, IllegalAccessException {
        Entity dataEntity = pm.getMetadataManager().getEntity(entityName);
        int entityCode = dataEntity.getEntityCode();
        String filter = String.format("([entityCode] = %d) and ([viewName] = '默认视图')", entityCode);
        List<DataListView> pojoList = queryListPojo(DataListView.class, SystemEntities.DataListView, filter, null, null, null);

        List<TableHeaderColumn> columnList = new ArrayList<>();
        Pagination pagination = null;
        StringBuffer selectFieldsSB = new StringBuffer();
        boolean hasSelectFieldsFlag = false;
        if (pojoList.size() > 0) {
            String headerJson = pojoList.get(0).getHeaderJson();
            if (StringUtils.isNotBlank(headerJson)) {
                columnList = JsonHelper.readJsonValue(headerJson, new TypeReference<List<TableHeaderColumn>>() {
                });
                if ((columnList != null) && (columnList.size() > 0)) {
                    hasSelectFieldsFlag = true;
                }
            }

            String paginationJson = pojoList.get(0).getPaginationJson();
            if (StringUtils.isNotBlank(paginationJson)) {
                pagination = JsonHelper.readJsonValue(paginationJson, new TypeReference<Pagination>() {
                });
            }
        }
        if (pagination == null) {
            pagination = new Pagination(1, 20);
        }

        boolean firstSelectFieldFlag = true;
        if (!hasSelectFieldsFlag) {
            Collection<Field> fieldCollection = dataEntity.getFieldSet();
            columnList = new ArrayList<>();
            for (Field field : fieldCollection) {
                if (field.isDefaultMemberOfListFlag()) {
                    if (firstSelectFieldFlag) {
                        selectFieldsSB.append(field.getName());
                        firstSelectFieldFlag = false;
                    } else {
                        selectFieldsSB.append(", ").append(field.getName());
                    }

                    TableHeaderColumn thColumn = new TableHeaderColumn();
                    thColumn.setProp(field.getName());
                    thColumn.setLabel(field.getLabel());
                    thColumn.setType(field.getType().getName());
                    TableHeaderMapping.setHeaderColumnDefaultProps(field.getType().getName(), thColumn);
                    columnList.add(thColumn);
                }
            }
        } else {
            for (TableHeaderColumn thc : columnList) {
                if (firstSelectFieldFlag) {
                    selectFieldsSB.append(thc.getProp());
                    firstSelectFieldFlag = false;
                } else {
                    selectFieldsSB.append(", ").append(thc.getProp());
                }
            }
        }

        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(entityName);
        querySchema.setSelectFields(selectFieldsSB.toString());
        querySchema.setFilter(null);

        Field idField = pm.getMetadataManager().getEntity(querySchema.getMainEntity()).getIdField();
        if (!MetadataHelper.containsIdField(querySchema, idField)) { //在查询字段中补充id字段！！
            querySchema.setSelectFields(idField.getName() + ", " + querySchema.getSelectFields());
        }

        String nameFieldName = dataEntity.getNameField() == null ? null : dataEntity.getNameField().getName();
        EntityBasicInfo entityBasicInfo = new EntityBasicInfo(dataEntity.getName(), dataEntity.getLabel(),
                dataEntity.getIdField().getName(), nameFieldName);
        List<Map<String, Object>> dataList = pm.createDataQuery().query(querySchema, pagination);
        return new ListQueryResult(dataList, pagination, columnList, entityBasicInfo);
    }

    public ReferenceQueryResult queryReferenceFieldRecord(String entityName,
                                                          String refFieldName,
                                                          Integer pageNo,
                                                          Integer pageSize,
                                                          String queryText,
                                                          String extraFilter,
                                                          String sort,
                                                          Filter formFilter,
                                                          Filter advFilter) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field refField = EntityHelper.getEntityField(entity,refFieldName);
        List<ReferenceModel> referenceSetting = refField.getReferenceSetting();
        if ((referenceSetting == null) || (referenceSetting.isEmpty())) {
            return createDefaultReferenceQueryResult(refField, pageNo, pageSize,
                    queryText, extraFilter,sort, formFilter, advFilter);
        }

        ReferenceModel referenceModel = referenceSetting.get(0);
        String refEntityName = referenceModel.getEntityName();
        Entity refEntity = pm.getMetadataManager().getEntity(refEntityName);
        List<Map<String, String>> columnList = new ArrayList<>();
        for (String fldName : referenceModel.getFieldList()) {
            Field field = EntityHelper.getEntityField(refEntity, fldName);
            if(field == null){
                continue;
            }
            //fldName新增可能是多级字段的逻辑，这里依然调用原来的组装方法
            Map<String, String> columnMap = buildColumnMap(field);
            //手动覆盖下name和label
            columnMap.put("prop", fldName);
            columnMap.put("label", EntityHelper.getEntityFieldLabel(refEntity, fldName));
            columnList.add(columnMap);
        }

        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(refEntityName);
        StringBuilder fieldsSb = new StringBuilder();
        fieldsSb.append(refEntity.getIdField().getName()).append(",");
        referenceModel.getFieldList().forEach(fName -> {
            fieldsSb.append(fName).append(",");
        });

        String idFieldName = refEntity.getIdField().getName();
        String nameFieldName = null;
        if (refEntity.getNameField() != null) {
            nameFieldName = refEntity.getNameField().getName();
            if (!referenceModel.getFieldList().contains(nameFieldName)) {
                fieldsSb.append(nameFieldName).append(",");
            }
        } else {
            nameFieldName = idFieldName;
        }
        querySchema.setSelectFields(fieldsSb.toString());
        querySchema.setSort(sort);

        buildReferenceQueryFilter(querySchema, nameFieldName, queryText, extraFilter, formFilter, advFilter);
        Pagination pagination = new Pagination(pageNo, pageSize);
        List<Map<String, Object>> dataList = queryListMap(querySchema, pagination);

        Filter queryPanel = null;
        if (StringUtils.isNotBlank( referenceSetting.get(0).getFilterJson() )) {
            queryPanel = JsonHelper.readJsonValue(referenceSetting.get(0).getFilterJson(),
                    new TypeReference<Filter>() {
            });
        }
        ReferenceQueryResult referenceQueryResult = new ReferenceQueryResult(columnList, dataList, pagination, idFieldName,
                nameFieldName, refEntityName, queryPanel);
        referenceQueryResult.setFieldStyleMap(referenceSetting.get(0).getFieldStyleMap());
        return referenceQueryResult;
    }

    private static Map<String, String> buildColumnMap(Field columnFld) {
        FieldType fldType = columnFld.getType();
        Map<String, String> columnMap = new HashMap<>();
        columnMap.put("prop", columnFld.getName());
        columnMap.put("label", columnFld.getLabel());
        columnMap.put("width", "160");
        if ((fldType == FieldTypes.INTEGER) || (fldType == FieldTypes.DECIMAL) || (fldType == FieldTypes.MONEY) ||
                (fldType == FieldTypes.PERCENT) || (fldType == FieldTypes.DATE) || (fldType == FieldTypes.DATETIME)) {
            columnMap.put("align", "right");
        } else {
            columnMap.put("align", "center");
        }
        columnMap.put("type", fldType.getName());
        return columnMap;
    }

    private ReferenceQueryResult createDefaultReferenceQueryResult(Field refField,
                                                                   Integer pageNo,
                                                                   Integer pageSize,
                                                                   String queryText,
                                                                   String extraFilter,
                                                                   String sort,
                                                                   Filter formFilter,
                                                                   Filter advFilter) {
        List<Map<String, String>> columnList = new ArrayList<>();
        Entity refEntity = refField.getReferTo().iterator().next();
        if (refEntity.getNameField() != null) {
            Map<String, String> columnMap = buildColumnMap(refEntity.getNameField());
            columnList.add(columnMap);
        } else {
            Map<String, String> columnMap = buildColumnMap(refEntity.getIdField());
            columnList.add(columnMap);
        }

        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(refEntity.getName());
        StringBuilder fieldsSb = new StringBuilder();
        fieldsSb.append(refEntity.getIdField().getName()).append(",");
        String idFieldName = refEntity.getIdField().getName();
        String nameFieldName = null;
        if (refEntity.getNameField() != null) {
            nameFieldName = refEntity.getNameField().getName();
            fieldsSb.append(nameFieldName).append(",");
        } else {
            nameFieldName = idFieldName;
        }
        querySchema.setSelectFields(fieldsSb.toString());
        querySchema.setSort(sort);
        buildReferenceQueryFilter(querySchema, nameFieldName, queryText, extraFilter, formFilter, advFilter);
        Pagination pagination = new Pagination(pageNo, pageSize);
        List<Map<String, Object>> dataList = queryListMap(querySchema, pagination);

        return new ReferenceQueryResult(columnList, dataList, pagination, idFieldName,
                nameFieldName, refEntity.getName(), null);
    }

    private static void buildReferenceQueryFilter(QuerySchema querySchema,
                                                  String nameFieldName,
                                                  String queryText,
                                                  String extraFilter,
                                                  Filter formFilter,
                                                  Filter advFilter) {
        String extraCondition = null;
        if (formFilter != null) {
            String filter = FilterHelper.toFilter(formFilter);
            if (StringUtils.isNotBlank(filter)) {
                extraCondition = filter;
            }
        }
        if (advFilter != null) {
            String advCondition = FilterHelper.toFilter(advFilter);
            querySchema.setFilter(FilterHelper.joinFilters("AND", extraFilter, extraCondition, advCondition));
        } else {
            if (StringUtils.isBlank(queryText)) {
                querySchema.setFilter(FilterHelper.joinFilters("AND", extraFilter, extraCondition));
            } else {
                querySchema.setFilter(FilterHelper.joinFilters("AND", extraFilter, extraCondition, String.format(" %s like '%%%s%%'", nameFieldName, queryText)));
            }
        }
    }


    public void saveReferenceFilterPanel(String entityName, String refFieldName, Filter filter) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field refField = entity.getField(refFieldName);
        List<ReferenceModel> rmList = refField.getReferenceSetting();
        if ((rmList != null) && !rmList.isEmpty()) {
            rmList.get(0).setFilterJson( JsonHelper.writeObjectAsString(filter) );
        }
        refField.setReferenceSetting(rmList);
        entityManagerService.updatePlainField(entity.getEntityCode(), refField);
    }

    public FormLayout getFormLayout(String entityName) {
        return getFormLayout(entityName, null,false);
    }

    public FormLayout getFormLayout(String entityName, String formId,boolean forcefully) {
        List<FormLayout> formLayoutList = getFormLayoutList(entityName);
        if(!forcefully){
            formLayoutList = formLayoutList.stream().filter(formLayout -> {
                String shareTo = formLayout.getShareTo();
                if (StringUtils.isBlank(shareTo)) {
                    return false;
                }
                return ShareHelper.shareToCaller(shareTo,null);
            }).collect(Collectors.toList());
        }

        if(StringUtils.isNotBlank(formId)){
            formLayoutList = formLayoutList.stream().filter(formLayout -> formLayout.getFormLayoutId().equals(ID.valueOf(formId))).collect(Collectors.toList());
        }
        if (formLayoutList.isEmpty()) {
            return null;
        }
        return formLayoutList.get(0);
    }

    public List<FormLayout> getFormLayoutList(String entityName) {
        Entity flEntity = pm.getMetadataManager().getEntity(entityName);
        int entityCode = flEntity.getEntityCode();
        String filter = String.format("([entityCode] = %d)", entityCode);
        List<FormLayout> pojoList;
        try {
            pojoList = queryListPojo(FormLayout.class, SystemEntities.FormLayout, filter, null, " layoutName ASC ", null);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("数据异常");
        }
        if (pojoList == null || pojoList.size() == 0) {
            return new ArrayList<>();
        }
        return pojoList;
    }


    public FormQueryResult queryFormDataForCreate(String entityName) {
        FormLayout formLayout = getFormLayout(entityName);
        if (formLayout == null) {
            throw new IllegalArgumentException(entityName + ": 尚未设计表单");
        }

        String layoutJson = formLayout.getLayoutJson();
        EntityRecord entityRecord = pm.newRecord(entityName);
        Map<String, FieldProps> fieldPropsMap = new HashMap<>();
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        setCreatorInfo(entity, entityRecord);
        Map<String, String> labelsMap = entityRecord.getLabelsMap();
        List<String> deletedFields = new ArrayList<>();

        return new FormQueryResult(layoutJson, fieldPropsMap, entityRecord, labelsMap, deletedFields);
    }


    /**
     * 数据删除后加入回收站
     *
     * @param recordId      删除数据的Id
     * @param entityName    删除数据的名称
     * @param deletedIdList 明细数据Id
     * @return
     */
    private ID insertRecycleBin(ID recordId, String entityName, List<String> deletedIdList, String deletedWith) {
        EntityRecord recycleBin = newRecord("RecycleBin");
        recycleBin.setFieldValue("entityCode", recordId.getEntityCode());
        recycleBin.setFieldValue("entityId", recordId.getId());
        //回收站名称字段限制长度
        if (entityName.length() > 50) {
            entityName = entityName.substring(0, 50) + "...";
        }
        recycleBin.setFieldValue("entityName", entityName);
        recycleBin.setFieldValue("deletedBy", ID.valueOf(callerContext.getCallerId()));
        recycleBin.setFieldValue("deletedOn", new java.util.Date());
        recycleBin.setFieldValue("detailEntityIds", String.join(",", deletedIdList));
        recycleBin.setFieldValue("deletedWith", deletedWith);
        return pm.insert(recycleBin);
    }


    private void setCreatorInfo(Entity entity, EntityRecord record) {
        ID callerId = ID.valueOf(callerContext.getCallerId());
        QueryCache queryCache = pm.getQueryCache();
        if (entity.containsField(CommonFields.createdBy)) {
            record.setFieldValue(CommonFields.createdBy, callerId);
            record.setFieldLabel(CommonFields.createdBy, userService.getUserName(callerId));
        }
        if (entity.containsField(CommonFields.ownerUser)) {
            record.setFieldValue(CommonFields.ownerUser, callerId);
            record.setFieldLabel(CommonFields.ownerUser, userService.getUserName(callerId));
        }
        ID departmentId = userService.getDepartmentIdOfUser(callerId);
        if (entity.containsField(CommonFields.ownerDepartment)) {
            record.setFieldValue(CommonFields.ownerDepartment, departmentId);
            record.setFieldLabel(CommonFields.ownerDepartment, userService.getDepartmentNameOfUser(callerId));
        }
    }

    public FormQueryResult queryFormDataForUpdate(String entityName, String recordId) {
        FormLayout formLayout = getFormLayout(entityName);
        if (formLayout == null) {
            throw new IllegalArgumentException(entityName + ": 尚未设计表单");
        }

        String layoutJson = formLayout.getLayoutJson();
        Map<String, FieldProps> fieldPropsMap = new HashMap<>();
        //TODO: 此处应该获取表单的显示字段，而不是查询全部字段！！

        //EntityRecord entityRecord = queryById(ID.valueOf(recordId));
        EntityRecord entityRecord = pm.newRecord(entityName);
        Map<String, Object> recordDataMap = queryMapById(ID.valueOf(recordId), null);
        entityRecord.setValuesMap(recordDataMap);

        Map<String, String> labelsMap = entityRecord.getLabelsMap();
        List<String> deletedFields = new ArrayList<>();

        return new FormQueryResult(layoutJson, fieldPropsMap, entityRecord, labelsMap, deletedFields);
    }

    /**
     * 获取源实体 引用的实体列表
     *
     * @param entityName 源实体
     * @param fieldName  引用字段名称
     * @return
     */
    public List<Map<String, Object>> queryEntityCodeListByEntity(String entityName, String fieldName, String appAbbr) {
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(entityName);
        querySchema.setSelectFields(fieldName);
        querySchema.setFilter(StrUtil.isNotBlank(appAbbr) ? String.format(" appAbbr = '%s' ",appAbbr) : " appAbbr is null ");
        querySchema.setGroupBy(fieldName);
        List<Map<String, Object>> query = pm.createDataQuery().query(querySchema, null);
        for (Map<String, Object> map : query) {
            int entityCode = (int) map.get(fieldName);
            if(!pm.getMetadataManager().containsEntity(entityCode)){
                continue;
            }
            map.put("entityCode", entityCode);
            map.put("entityName", pm.getMetadataManager().getEntity(entityCode).getName());
        }
        return query;
    }

    /**
     * 通过引用名称查询引用ID
     *
     * @param refEntity 引用实体
     * @param nameKey   引用字段名称
     * @return
     */
    public ID queryReferenceIdByName(Entity refEntity, String nameKey) {
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(refEntity.getName());
        querySchema.setSelectFields(refEntity.getIdField().getName());
        String filter = String.format("[%s] = '%s' ", refEntity.getNameField().getName(), nameKey);
        querySchema.setFilter(filter);
        List<Map<String, Object>> dataList = queryListMap(querySchema, new Pagination(1, 1));
        if (CollectionUtil.isNotEmpty(dataList)) {
            return (ID) dataList.get(0).get(refEntity.getIdField().getName());
        }
        return null;
    }


    /**
     * 查询列表数据统计
     *
     * @param querySchema
     * @param statisticsList
     * @return
     */
    public List<Map<String, Object>> queryListStatistics(QuerySchema querySchema, List<ListQueryStatistics> statisticsList) {
        if (CollUtil.isEmpty(statisticsList) || statisticsList.size() == 0) {
            return null;
        }
        Entity entity = pm.getMetadataManager().getEntity(querySchema.getMainEntity());

        String selectFields = statisticsList.stream()
                .filter(statistics -> entity.containsField(statistics.getFieldName()))
                .map(statistics -> CalcModeEnum.getCalcModeEnum(statistics.getCalcMode()).getCalcSql(statistics.getFieldName()))
                .collect(Collectors.joining(","));

        //增加权限过滤sql
        String existingFilter = querySchema.getFilter();
        //数据读取权限
        String joinFilter = addRightFilter(entity, existingFilter);

        StringBuffer easySql = new StringBuffer("SELECT ").append(selectFields).append(" FROM ").append(querySchema.getMainEntity());
        if(joinFilter != null && !joinFilter.isEmpty()){
            easySql = easySql.append(" WHERE ").append(joinFilter);
        }

        SelectStatement selectStatement = QueryHelper.cretedQueryHelper().compileEasySql(pm.getMetadataManager(), easySql.toString());
        List<Map<String, Object>> resultList = new JdbcTemplate(pm.getDataSource()).query(selectStatement.toString(), rs -> {
            rs.next();
            List<Map<String, Object>> result = new ArrayList<>(statisticsList.size());
            for (int i = 0; i < statisticsList.size(); i++) {
                Map<String, Object> statistics = new HashMap<>();
                statistics.put("fieldName", statisticsList.get(i).getFieldName());
                statistics.put("label", statisticsList.get(i).getLabel());
                Object num = rs.getObject(i + 1);
                if (num != null) {
                    num = new BigDecimal(((Number) num).doubleValue()).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                }
                statistics.put("value", num);
                result.add(statistics);
            }
            return result;
        });
        return resultList;
    }


    /**
     * 执行删除触发器
     * @param recordId
     */
    private void executeDeleteTrigger(ID recordId) {
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null) {
            TriggerLock triggerLock = triggerService.getTriggerLock();
            triggerLock.setDeleteRecordIdList(triggerService.getDeleteRecordIdList());
            triggerLock.getDeleteRecordIdList().add(recordId.getId());
            triggerService.executeTrigger(TriggerWhenEnum.DELETE, recordId, triggerLock);
        }
    }

    /**
     * 明细实体排序
     * @param entityName 实体名称
     * @param queryData 明细数据集合
     */
    private void sortDetailRecordList(String entityName, List<Map<String, Object>> queryData) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        String displayOrderField = EntityExtraAttrEnum.DISPLAY_ORDER_FIELD.getAttribute(entity);
        if (displayOrderField != null && entity.containsField(displayOrderField)) {
            Boolean autoDisplayOrder = EntityExtraAttrEnum.AUTO_DISPLAY_ORDER.getBooleanAttribute(entity, true);
            Boolean detailEntityDisplayOrderType = EntityExtraAttrEnum.DISPLAY_ORDER_IS_ASC.getBooleanAttribute(entity, true);
            if (autoDisplayOrder) {
                queryData.sort(Comparator.comparing(map -> map.get(displayOrderField) == null ? BigDecimal.ZERO : (BigDecimal) map.get(displayOrderField)));
            } else {
                Comparator<Map<String, Object>> comparator = (o1, o2) -> {
                    try {
                        if (o1 instanceof Number) {
                            return Double.compare(((Number) o1).doubleValue(), ((Number) o2).doubleValue());
                        } else if (o1 instanceof Date) {
                            return ((Date) o1).compareTo((Date) o2);
                        } else {
                            return String.valueOf(o1).compareTo(String.valueOf(o2));
                        }
                    } catch (Exception e) {
                        throw new IllegalArgumentException("字段类型不匹配或格式错误", e);
                    }
                };
                queryData.sort(detailEntityDisplayOrderType ? comparator : comparator.reversed());
            }
        }
    }


    /**
     * 给明细数据设置排序值
     *
     * @param detailEntity 明细实体名称
     * @param detailList   数据集合
     */
    private void setDisplayOrder(Entity detailEntity, List<Map<String, Object>> detailList) {
        if (detailList == null || detailList.isEmpty()) {
            return;
        }
        String displayOrderField = EntityExtraAttrEnum.DISPLAY_ORDER_FIELD.getAttribute(detailEntity);
        Boolean autoDisplayOrder = EntityExtraAttrEnum.AUTO_DISPLAY_ORDER.getBooleanAttribute(detailEntity, true);
        if (displayOrderField == null || !detailEntity.containsField(displayOrderField) || !autoDisplayOrder) {
            return;
        }
        Field orderField = detailEntity.getField(displayOrderField);
        if(orderField.getType() != FieldTypes.DECIMAL){
            return;
        }
        List<BigDecimal> displayOrderList = detailList.stream().map(map -> {
            if (map.get(displayOrderField) == null) {
                return null;
            }
            Number number = (Number) map.get(displayOrderField);
            return BigDecimal.valueOf(number.doubleValue());
        }).collect(Collectors.toList());
        CollectHelper.buildDisplayOrder(displayOrderList,orderField.getFieldViewModel().getPrecision());

        for (int i = 0; i < detailList.size(); i++) {
            detailList.get(i).put(displayOrderField, displayOrderList.get(i));
        }
    }

}
