package cn.granitech.business.service;

import cn.granitech.business.plugins.workFlow.FlowRelatedService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.ReservedFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.dbmapping.DBMappingManager;
import cn.granitech.variantorm.exception.DuplicatedEntityException;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.variantorm.pojo.TagModel;
import cn.granitech.variantorm.util.MDHelper;
import cn.granitech.web.constant.ApprovalConstant;
import cn.granitech.web.enumration.EntityExtraAttrEnum;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.pojo.CopyEntityBody;
import cn.granitech.web.pojo.ExportEntityBody;
import cn.granitech.web.pojo.FormLayout;
import cn.granitech.web.pojo.KeyValueEntry;
import cn.granitech.web.pojo.exportData.ExportEntity;
import cn.granitech.web.pojo.exportData.ExportEntityData;
import cn.granitech.web.pojo.exportData.ExportField;
import cn.hutool.core.comparator.PinyinComparator;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONReader;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/10 12:32
 * @Version: 1.0
 */

@Service
public class EntityManagerService extends BaseService {

    @Autowired
    DBMappingManager dbMappingManager;

    @Autowired
    PersistenceManager persistenceManager;

    @Autowired
    OptionManagerService optionManagerService;

    @Autowired
    TagManagerService tagManagerService;

    @Autowired
    FormLayoutManager formLayoutManager;

    @Autowired
    RoleService roleService;

    @Autowired
    PluginService pluginService;

    @Resource
    AppService appService;

    @Resource
    RedisUtil redisUtil;

    public MetadataManager getMetadataManager() {
        return persistenceManager.getMetadataManager();
    }

    @Transactional
    public void createEntity(Entity entity, String mainEntityName) {
        if (getMetadataManager().containsEntity(entity.getName())) {
            throw new DuplicatedEntityException("实体已存在!");
        }

        if (entity.getEntityCode() != null) {
            if (getMetadataManager().containsEntity(entity.getEntityCode()))
                throw new DuplicatedEntityException("entityCode[" + entity.getEntityCode() + "]已存在!");
        }

        if (StringUtils.isBlank(entity.getPhysicalName())) {
            entity.setPhysicalName("t_" + entity.getName().toLowerCase());
        }
        if (entity.isDetailEntityFlag()) {
            Entity mainEntity = getMetadataManager().getEntity(mainEntityName);
            entity.setMainEntity(mainEntity);
        }
        Field idField = new Field();
        String idFieldName = entity.getName().substring(0, 1).toLowerCase() +
                entity.getName().substring(1) + "Id";
        idField.setName(idFieldName);
        idField.setLabel("id主键");
        idField.setPhysicalName(idField.getName());
        idField.setType(FieldTypes.PRIMARYKEY);
        idField.setIdFieldFlag(true);
        entity.setIdField(idField);
        if(StrUtil.isBlank(entity.getAppAbbr())){
            dbMappingManager.createEntity(entity);
        }else{
            EntityRecord record = appService.queryAppByAbbr(entity.getAppAbbr());
            if(record == null){
                throw new ServiceException("当前应用不存在或已删除!");
            }
            int startingCode = record.getFieldValue("startingCode");
            int entityNumber = record.getFieldValue("entityNumber");
            dbMappingManager.createAppEntity(entity,startingCode,entityNumber);
        }

        //创建主从实体关联字段
        //TODO: 并且检查主从实体是否互相循环引用！！
        if (entity.isDetailEntityFlag()) {
            Field mainDetailField = new Field();
            mainDetailField.setName("md" + mainEntityName + "Id");
            mainDetailField.setLabel("主从关联Id");
            mainDetailField.setPhysicalName(mainDetailField.getName());
            mainDetailField.setType(FieldTypes.REFERENCE);
            mainDetailField.setNullable(false);
            mainDetailField.setCreatable(true);
            mainDetailField.setUpdatable(false);
            mainDetailField.setIdFieldFlag(false);
            mainDetailField.setDefaultMemberOfListFlag(true);
            mainDetailField.setMainDetailFieldFlag(true);
            Entity mainEntity = getMetadataManager().getEntity(mainEntityName);
            Set<Entity> referTo = new HashSet<Entity>() {{
                add(mainEntity);
            }};
            mainDetailField.setReferTo(referTo);
            mainDetailField.setOwner(entity);
            dbMappingManager.createField(entity.getEntityCode(), mainDetailField);
        }
        //重新刷角色
        roleService.loadRoleCache();
    }

    public List<String> getAllTagsOfEntity(String appAbbr) {
        List<String> tagsList = StrUtil.isBlank(appAbbr) ? getMetadataManager().getAllTagsOfEntity() : getMetadataManager().getAllTagsOfApp(appAbbr);
        tagsList.sort(new PinyinComparator());
        return tagsList;
    }

    @Transactional
    public void updateEntity(Entity entity) {
        dbMappingManager.updateEntity(entity);
    }

    @Transactional
    public void updateEntityNameField(Entity entity, Field newNameField) {
        Field oldNameField = entity.getNameField();
        if (oldNameField != null) {
            oldNameField.setNameFieldFlag(false);
            dbMappingManager.updateField(entity.getEntityCode(), oldNameField);
        }
        entity.setNameField(newNameField);
        dbMappingManager.updateEntity(entity);
        dbMappingManager.updateField(entity.getEntityCode(), newNameField);

        //异步执行清除名称缓存
        CompletableFuture.runAsync(() -> {
            redisUtil.removePattern(RedisKeyEnum.REFERENCE_CACHE.getKey(String.format("%07d", entity.getEntityCode())));
            redisUtil.removePattern(RedisKeyEnum.REFERENCE_CACHE.getKey(String.format("%08d", entity.getEntityCode())));
        });
    }


    @Transactional
    public void updateDisplayOrderField(String entityName,String fieldName,boolean autoDisplayOrder,boolean displayOrderIsAsc) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if(!entity.isDetailEntityFlag()){
            throw new ServiceException("非明细实体无法设置排序字段！");
        }
        Map<String, String> extraAttrs = entity.getExtraAttrs();
        if(extraAttrs == null){
            extraAttrs = new HashMap<>();
        }
        extraAttrs.put(EntityExtraAttrEnum.DISPLAY_ORDER_FIELD.getName(),fieldName);
        if(fieldName != null && entity.containsField(fieldName) && entity.getField(fieldName).getType() != FieldTypes.DECIMAL){
            autoDisplayOrder = false;
        }
        extraAttrs.put(EntityExtraAttrEnum.AUTO_DISPLAY_ORDER.getName(), String.valueOf(autoDisplayOrder));
        extraAttrs.put(EntityExtraAttrEnum.DISPLAY_ORDER_IS_ASC.getName(),String.valueOf(displayOrderIsAsc));
        entity.setExtraAttrs(extraAttrs);
        dbMappingManager.updateEntity(entity);
    }

    public Boolean entityCanBeDeleted(String entityName) {
        //TODO 添加更多删除判断逻辑
        return !SystemEntities.isInternalEntity(entityName) && !SystemEntities.isSystemEntity(entityName);
    }

    @Transactional
    public void deleteEntity(String entityName) throws JsonProcessingException {
        Entity deleteEntity = getMetadataManager().getEntity(entityName);
        if (ObjectUtil.isNull(deleteEntity)) {
            return;
        }
        //前置校验
        List<String> referFieldList = new ArrayList<>();
        List<String> syncFieldList = new ArrayList<>();
        pm.getMetadataManager().getEntitySet().forEach(entity -> {
            if (entity.getName().equals(entityName)) {
                return;
            }
            entity.getFieldSet().forEach(field -> {
                if (field.getType() == FieldTypes.REFERENCE) {
                    field.getReferTo().forEach(referEntity -> {
                        if (referEntity.getName().equals(entityName)) {
                            referFieldList.add(String.format("%s.%s", entity.getLabel(), field.getLabel()));
                        }
                    });
                } else if (field.getType() == FieldTypes.OPTION
                        && EntityHelper.isSyncOptionField(field) 
                        && field.getFieldViewModel().getOptionSyncModel().getEntityName().equals(entityName)){
                    syncFieldList.add(String.format("%s.%s", entity.getLabel(), field.getLabel()));
                } else if (field.getType() == FieldTypes.TAG
                        && EntityHelper.isSyncTagField(field)
                        && field.getFieldViewModel().getTagSyncModel().getEntityName().equals(entityName)){
                    syncFieldList.add(String.format("%s.%s", entity.getLabel(), field.getLabel()));
                }
            });
        });
        if (!referFieldList.isEmpty()) {
            throw new ServiceException("实体已被其他实体引用（%s）,请先删除相关字段", String.join(",", referFieldList));
        }
        if (!syncFieldList.isEmpty()) {
            throw new ServiceException("（%s）同步了当前实体字段,请先删除相关字段", String.join(",", syncFieldList));
        }

        dbMappingManager.deleteEntity(entityName);

        //为降低模块代码耦合，应使用事件通知方式！！
        formLayoutManager.deleteEntityLayout(deleteEntity.getEntityCode());
        roleService.deleteEntityRight(deleteEntity.getEntityCode());
        //重新刷新角色缓存
        roleService.loadRoleCache();

        //冲洗实体相关模块数据
        clearRelatedEntityData(deleteEntity);
    }

    @Transactional
    public void createPlainField(int entityCode, Field field) {
        if (MysqlKeywordHelper.containsKeyword(field.getName())) {
            throw new ServiceException("字段名称不能使用数据库关键字！");
        }
        dbMappingManager.createField(entityCode, field);
    }

    @Transactional
    public void createOptionField(int entityCode, Field field, List<KeyValueEntry<String, Integer>> optionList) {
        if (MysqlKeywordHelper.containsKeyword(field.getName())) {
            throw new ServiceException("字段名称不能使用数据库关键字！");
        }
        dbMappingManager.createField(entityCode, field);
        if (!optionList.isEmpty()) {
            optionManagerService.saveOptionList(field.getOwner().getName(), field.getName(), optionList);
        }
    }

    @Transactional
    public void updateOptionField(int entityCode, Field field, List<KeyValueEntry<String, Integer>> optionList) {
        updatePlainField(entityCode, field);
        optionManagerService.saveOptionList(field.getOwner().getName(), field.getName(), optionList);
    }

    @Transactional
    public void createTagField(int entityCode, Field field, List<String> tagList) {
        if (MysqlKeywordHelper.containsKeyword(field.getName())) {
            throw new ServiceException("字段名称不能使用数据库关键字！");
        }
        dbMappingManager.createField(entityCode, field);
        if (!tagList.isEmpty()) {
            tagManagerService.saveTagList(field.getOwner().getName(), field.getName(), tagList);
        }
    }

    @Transactional
    public void updateTagField(int entityCode, Field field, List<String> tagList) {
        updatePlainField(entityCode, field);
        tagManagerService.saveTagList(field.getOwner().getName(), field.getName(), tagList);
    }

    @Transactional
    public void updatePlainField(int entityCode, Field field) {
        Entity entity = getMetadataManager().getEntity(entityCode);
        if (!entity.containsField(field.getName())) {
            throw new IllegalArgumentException("invalid field name: [" + field.getName() + "]");
        } else {
            field.setOwner(entity);
            field.setEntityCode(entityCode);

            Field oldField = entity.getField(field.getName());
            /* 前端没有传入的属性值，需要设置原始值，以防保存时被清空，begin */
            field.setName(oldField.getName());
            field.setPhysicalName(oldField.getPhysicalName());
            field.setType(oldField.getType());
            field.setDisplayOrder(oldField.getDisplayOrder());
            field.setDescription(oldField.getDescription());
            field.setIdFieldFlag(oldField.isIdFieldFlag());
            field.setNameFieldFlag(oldField.isNameFieldFlag());
            field.setMainDetailFieldFlag(oldField.isMainDetailFieldFlag());
            /* end */
        }
        dbMappingManager.updateField(entityCode, field);
    }

    public boolean isReservedField(String fieldName, String entityName) {
        Field field = getMetadataManager().getEntity(entityName).getField(fieldName);
        return MDHelper.isReservedField(field);
    }

    //@Transactional
    public Boolean fieldCanBeDeleted(String entityName, String fieldName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if (entity.getNameField() != null && entity.getNameField().getName().equals(fieldName)) {
            throw new ServiceException("该字段为名称字段，不可删除！请先修改名称字段");
        }
        return !ReservedFields.isReservedField(entityName, fieldName);
    }

    public Boolean fieldCanBeEdited(String entityName, String fieldName) {
        if (SystemEntities.User.equals(entityName) && "roles".equals(fieldName)) {
            return false;
        }
        return !CommonFields.containField(fieldName);
    }


    @Transactional
    public void deleteField(String entityName, String fieldName) throws IllegalAccessException {
        Boolean canBeDeleted = fieldCanBeDeleted(entityName, fieldName);
        if (!canBeDeleted) {
            throw new IllegalAccessException("System field or reserved field can not be deleted!");
        }
        dbMappingManager.deleteField(entityName, fieldName);
    }

    @Transactional
    public void createApprovalSystemFields(int entityCode) {
        Entity entity = getMetadataManager().getEntity(entityCode);
        dbMappingManager.createApprovalSystemFields(entity);

        //更新历史数据的状态为待提交
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put(CommonFields.approvalStatus, ApprovalConstant.APPROVAL_STATUS_PENDING);
        pm.batchUpdate(entity.getName(),paramMap," true ");
    }

    /**
     * 获取引用某实体的其他实体集合
     *
     * @param entityName               被引用实体名称
     * @param internalEntitiesIncluded 是否包含内部实体
     * @param systemEntitiesIncluded   是否包含系统实体
     * @return 实体集合Set
     */
    @Transactional
    public Set<Entity> getReferToEntitySet(String entityName, Boolean internalEntitiesIncluded, Boolean systemEntitiesIncluded) {
        Set<Entity> resultSet = new LinkedHashSet<>();
        Entity originalEntity = getMetadataManager().getEntity(entityName);
        for (Entity entity : getMetadataManager().getEntitySet()) {
            for (Field field : entity.getFieldSet()) {
                if ((field.getType() == FieldTypes.REFERENCE) && (field.getReferTo().contains(originalEntity))) {
                    if (!entity.getName().equals(entityName)) {
                        if (SystemEntities.isInternalEntity(entity.getName()) && internalEntitiesIncluded) {
                            resultSet.add(entity);
                        } else if (SystemEntities.isSystemEntity(entity.getName()) && systemEntitiesIncluded) {
                            resultSet.add(entity);
                        } else if (!SystemEntities.isInternalEntity(entity.getName()) && !SystemEntities.isSystemEntity(entity.getName())) {
                            resultSet.add(entity);
                        }
                    }
                }
            }
        }

        return resultSet;
    }


    public List<Map<String, Object>> queryEntityList(int entityCode, boolean queryMain
            , boolean queryReference, boolean queryReferenced, boolean querySystem
            , boolean queryBuiltIn) {
        return queryEntityList(entityCode,queryMain,queryReference,queryReferenced,querySystem,queryBuiltIn,1);
    }

    /**
     * 获取主实体相关实体数据
     *
     * @param entityCode      实体code
     * @param queryMain       是否查询出主实体
     * @param queryReference  是否查询主实体引用的实体
     * @param queryReferenced 是否查询引用主实体的实体
     * @param querySystem     是否查询系统实体
     * @param queryBuiltIn    是否查询内置实体
     * @param queryLevel      引用主实体的实体 查询层级
     * @return
     */
    public List<Map<String, Object>> queryEntityList(int entityCode, boolean queryMain
            , boolean queryReference, boolean queryReferenced, boolean querySystem
            , boolean queryBuiltIn,int queryLevel) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        MetadataManager metadataManager = getMetadataManager();
        Entity mainEntity = metadataManager.getEntity(entityCode);
        //获取主实体引用的实体
        if (queryReference) {
            mainEntity.getFieldSet().forEach(field -> {
                if (field.getType() == FieldTypes.REFERENCE) {
                    Entity reference = field.getReferTo().iterator().next();
                    if (!querySystem && SystemEntities.isSystemEntity(reference.getName())) {
                        return;
                    }
                    Map<String, Object> entityMap = new HashMap<>();
                    entityMap.put("entityName", reference.getName());
                    entityMap.put("entityCode", reference.getEntityCode());
                    entityMap.put("label", String.format("%s(%s)", reference.getLabel(), field.getLabel()));
                    entityMap.put("entityLabel", reference.getLabel());
                    entityMap.put("fieldName", field.getName());
                    entityMap.put("isReferenced", false);
                    resultList.add(entityMap);
                }
            });
        }
        //获取引用主实体的实体
        if (queryReferenced) {
            resultList.addAll(queryReferencedMapList(mainEntity,querySystem,queryBuiltIn,queryLevel,new ArrayList<>()));
        }
        //获取主实体
        if (queryMain) {
            Map<String, Object> entityMap = new HashMap<>();
            entityMap.put("entityCode", mainEntity.getEntityCode());
            entityMap.put("entityName", mainEntity.getName());
            entityMap.put("label", mainEntity.getLabel());
            entityMap.put("isReferenced", false);
            resultList.add(entityMap);
        }
        //内置实体
        if (queryBuiltIn) {
            for (Entity builtInEntity : EntityHelper.getBuiltInEntityList()) {
                Map<String, Object> entityMap = new HashMap<>();
                entityMap.put("entityName", builtInEntity.getName());
                entityMap.put("entityCode", builtInEntity.getEntityCode());
                entityMap.put("entityLabel", builtInEntity.getLabel());
                entityMap.put("fieldName", "recordId");
                entityMap.put("isReferenced", false);
                resultList.add(entityMap);
            }
        }
        return resultList;
    }


    private List<Map<String, Object>> queryReferencedMapList(Entity mainEntity,boolean querySystem,boolean queryBuiltIn,int queryLevel,List<Field> referFields){
        List<Map<String, Object>> referencedMapList = new ArrayList<>();
        if(referFields.size() >= queryLevel){
            return referencedMapList;
        }
        getMetadataManager().getEntitySet().forEach(entity -> {
            if (entity.isDetailEntityFlag()) {
                return;
            }
            entity.getFieldSet().forEach(field -> {
                if (field.getType() != FieldTypes.REFERENCE) {
                    return;
                }
                if (field.getReferTo().size() == 0) {
                    return;
                }
                Entity reference = field.getReferTo().iterator().next();
                if (!reference.equals(mainEntity)) {
                    return;
                }
                if (!querySystem && SystemEntities.isSystemEntity(reference.getName())) {
                    return;
                }
                if (!queryBuiltIn && SystemEntities.isInternalEntity(reference.getName())) {
                    return;
                }
                List<Field> fields = Stream.concat(Stream.of(field), referFields.stream()).collect(Collectors.toList());
                Map<String, Object> entityMap = new HashMap<>();
                entityMap.put("entityName", entity.getName());
                entityMap.put("entityCode", entity.getEntityCode());
                entityMap.put("label", String.format("%s(%s)(N)", entity.getLabel(), fields.stream().map(Field::getLabel).collect(Collectors.joining("."))));
                entityMap.put("entityLabel", entity.getLabel());
                entityMap.put("fieldName", fields.stream().map(Field::getName).collect(Collectors.joining(".")));
                entityMap.put("isReferenced", true);
                referencedMapList.add(entityMap);

                referencedMapList.addAll(queryReferencedMapList(entity,querySystem,queryBuiltIn,queryLevel,fields));
            });
        });
        return referencedMapList;
    }


    /**
     * 冲洗实体相关模块数据
     */
    private void clearRelatedEntityData(Entity entity) {
        Integer entityCode = entity.getEntityCode();
        String entityNameFilter = String.format("%s = '%s'", DbHelper.getQuotedIdentifier("entityName"), entity.getName());
        String entityCodeFilter = String.format("%s = '%s'", DbHelper.getQuotedIdentifier("entityCode"), entityCode);
        String entityIdFilter = String.format("%s LIKE '%s%%'", DbHelper.getQuotedIdentifier("entityId"), ID.getPrefix(entityCode));

        //审批相关模块  -- flow、task、history未删(存在嵌套，需要递归删除，性能问题)
        batchDeleteRecord(SystemEntities.ApprovalConfig, entityCodeFilter);
        batchDeleteRecord(SystemEntities.ApprovalTask, entityIdFilter);

        //-----触发器相关模块
        batchDeleteRecord(SystemEntities.TriggerConfig, entityCodeFilter);
        batchDeleteRecord(SystemEntities.TriggerLog, String.format(" %s LIKE '%s%%' ", DbHelper.getQuotedIdentifier("recordId"), ID.getPrefix(entityCode)));

        //报表设计相关模块
        batchDeleteRecord(SystemEntities.ReportConfig, entityCodeFilter);

        //变更历史相关模块
        batchDeleteRecord(SystemEntities.RevisionHistory, entityCodeFilter);

        //回收站相关模块
        batchDeleteRecord(SystemEntities.RecycleBin, entityCodeFilter);

        //消息通知相关模块
        batchDeleteRecord(SystemEntities.Notification, String.format(" %s LIKE '%s%%' ", DbHelper.getQuotedIdentifier("relatedRecord"), ID.getPrefix(entityCode)));

        //表单设计相关模块
        batchDeleteRecord(SystemEntities.LayoutConfig, entityCodeFilter);
        batchDeleteRecord(SystemEntities.FormLayout, entityCodeFilter);

        //单选、多选、多引用相关模块
        batchDeleteRecord(SystemEntities.OptionItem, entityNameFilter);
        batchDeleteRecord(SystemEntities.TagItem, entityNameFilter);
        batchDeleteRecord(SystemEntities.ReferenceListMap, entityNameFilter);

        //外置表单模块
        batchDeleteRecord(SystemEntities.ExternalForm, entityCodeFilter);

        //实体相关缓存数据
        String entityCodePre = StrUtil.padPre(String.valueOf(entityCode), 7, '0');
        redisUtil.removePattern(RedisKeyEnum.REFERENCE_LIST_MAP.getKey(entity.getName()) + "*");
        redisUtil.removePattern(RedisKeyEnum.QUICK_FILTER.getKey(entity.getName()) + "*");
        redisUtil.removePattern(RedisKeyEnum.REFERENCE_CACHE.getKey(entityCodePre) + "*");
        redisUtil.removePattern(RedisKeyEnum.USER_LAYOUT_CACHE.getKey("FILTER:" + entity.getName()) + "*");
        redisUtil.removePattern(RedisKeyEnum.USER_LAYOUT_CACHE.getKey("LIST:" + entity.getName()) + "*");
        redisUtil.removePattern(RedisKeyEnum.USER_LAYOUT_CACHE.getKey("NAV:" + entityCodePre) + "*");
    }

    /**
     * 多状态字段渲染返回给前端
     */
    public void putFieldOptionData(Field field, Map<String, Object> fieldMap) {
        if (field.getType() == FieldTypes.OPTION || field.getType() == FieldTypes.TAG || field.getType() == FieldTypes.STATUS) {
            Entity refOrEntity = EntityHelper.getEntity(field.getEntityCode());
            String realFileIdName = field.getName();

            //如果带.标识引用字段，需要截取
            if (realFileIdName.contains(".")) {
                realFileIdName = realFileIdName.substring(realFileIdName.lastIndexOf(".") + 1);
            }

            List<?> dataList = null;

            if (field.getType() == FieldTypes.OPTION) {
                dataList = optionManagerService.getOptionList(refOrEntity.getName(), realFileIdName);
            } else if (field.getType() == FieldTypes.TAG) {
                dataList = tagManagerService.getTagList(refOrEntity.getName(), realFileIdName);
            } else if (field.getType() == FieldTypes.STATUS) {
                dataList = optionManagerService.getStatusList(realFileIdName);
            }

            if (dataList != null) {
                fieldMap.put("optionData", dataList);
            }
        }
    }

    /**
     * 复制实体
     *
     * @param copyEntityBody
     */
    @Transactional(propagation = Propagation.NESTED)
    public void copyEntity(CopyEntityBody copyEntityBody) {
        Entity sourceEntity = copyEntityBody.getSourceEntity();
        //获取原实体的数据
        Entity oldEntity = EntityHelper.getEntity(sourceEntity.getEntityCode());

        //复制实体
        CopyEntityHelper.copyEntityData(sourceEntity, oldEntity, copyEntityBody.getMainEntityName());

        //复制字段
        Entity newEntity = EntityHelper.getEntity(sourceEntity.getName());
        CopyEntityHelper.copyPlainFields(oldEntity, newEntity);

        //设置新实体字段名称
        if (oldEntity.getNameField() != null) {
            Field field = newEntity.getField(oldEntity.getNameField().getName());
            newEntity.setNameField(field);
            dbMappingManager.updateEntity(newEntity);
            dbMappingManager.updateField(newEntity.getEntityCode(), newEntity.getNameField());
        }

        int operations = copyEntityBody.getOperations();
        //表单设计
        if ((operations & CopyEntityHelper.FORM_DESIGN) != 0) {
            CopyEntityHelper.handleFormDesign(oldEntity, newEntity);
        }

        //列表设计
        if ((operations & CopyEntityHelper.LIST_DESIGN) != 0) {
            CopyEntityHelper.handleListDesign(oldEntity, newEntity);
        }

        //审批流程
        if ((operations & CopyEntityHelper.APPROVAL_PROCESS) != 0) {
            CopyEntityHelper.handleApprovalProcess(oldEntity, newEntity);
        }

    }
    /**
     * 获取引用字段的明细实体
     * @param entityName 实体名称
     * @param fieldName 引用字段名称
     * @return
     */
    public List<Map<String, Object>> queryEntityListByReferenceField(String entityName, String fieldName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if(entity == null){
            throw new ServiceException("实体不存在或已删除！");
        }
        if(!entity.containsField(fieldName)){
            throw new ServiceException("引用字段不存在或已删除！");
        }
        Field field = entity.getField(fieldName);
        Set<Entity> referTo = field.getReferTo();
        if(!field.getType().equals(FieldTypes.REFERENCE) || referTo == null || referTo.isEmpty()){
            throw new ServiceException("选择的字段不是引用字段！");
        }
        Entity referenceEntity = referTo.iterator().next();
        if(referenceEntity == null){
            throw new ServiceException("未找到引用的实体！");
        }
        List<Map<String, Object>> resultList = new ArrayList<>();
        Set<Entity> detailEntitySet = referenceEntity.getDetailEntitySet();
        for (Entity detailEntity : detailEntitySet) {
            Map<String, Object> entityMap = new HashMap<>();
            entityMap.put("entityName", detailEntity.getName());
            entityMap.put("entityCode", detailEntity.getEntityCode());
            entityMap.put("entityLabel", detailEntity.getLabel());
            entityMap.put("fieldName", field.getName());
            entityMap.put("isReferenced", false);
            resultList.add(entityMap);
        }
        return resultList;
    }


    public ExportEntityData quertExportEntityData(ExportEntityBody exportEntityBody){
        ExportEntityData exportEntityData = new ExportEntityData();
        for (String entityName : exportEntityBody.getNames()) {
            Entity entity = pm.getMetadataManager().getEntity(entityName);
            exportEntityData.getEntityList().add(new ExportEntity(entity));

            if(exportEntityBody.isExportFormLayout()){
                //表单设计
                List<EntityRecord> formLayouts = super.queryListRecord(SystemEntities.FormLayout, String.format(" entityCode = %s ",entity.getEntityCode()), null, null, null);
                if (formLayouts != null && !formLayouts.isEmpty()) {
                    exportEntityData.getFormLayoutList().addAll(formLayouts.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList()));
                }
            }

            if(exportEntityBody.isExportLayoutConfig()){
                //列表设计
                List<EntityRecord> layoutConfigs = super.queryListRecord(SystemEntities.LayoutConfig, String.format(" entityCode = %s ",entity.getEntityCode()), null, null, null);
                if (layoutConfigs != null && !layoutConfigs.isEmpty()) {
                    clearAppAbbr(layoutConfigs);
                    exportEntityData.getLayoutConfigList().addAll(layoutConfigs.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList()));
                }
            }

            if(exportEntityBody.isExportApprovalConfig()){
                //审批流程配置
                String configFilter = String.format(" entityCode = '%s'  AND  approvalFlowId is not null ", entity.getEntityCode());
                List<EntityRecord> configList = super.queryListRecord(SystemEntities.ApprovalConfig, configFilter, null, null, null);
                if (configList != null && !configList.isEmpty()) {
                    clearAppAbbr(configList);
                    exportEntityData.getApprovalConfigList().addAll(configList.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList()));

                    for (EntityRecord configRecord : configList) {
                        String flowFilter = String.format(" approvalConfigId = '%s' ", configRecord.id());
                        EntityRecord flowRecord = super.queryOneRecord(SystemEntities.ApprovalFlow, flowFilter, null, " [createdOn] DESC ");
                        if (flowRecord != null) {
                            exportEntityData.getApprovalFlowMap().put(configRecord.id().toString(),flowRecord.getValuesMap());
                        }
                    }
                }
            }

            if(exportEntityBody.isExportReportConfig()){
                //报表设计
                List<EntityRecord> entityRecordList = super.queryListRecord(SystemEntities.ReportConfig, String.format(" entityCode = %s ",entity.getEntityCode()), null, null, null);
                if (entityRecordList != null && !entityRecordList.isEmpty()) {
                    clearAppAbbr(entityRecordList);
                    exportEntityData.getReportConfigList().addAll(entityRecordList.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList()));
                }
            }

            if(exportEntityBody.isExportTriggerConfig()){
                //触发器
                List<EntityRecord> entityRecordList = super.queryListRecord(SystemEntities.TriggerConfig, String.format(" entityCode = %s ",entity.getEntityCode()), null, null, null);
                if (entityRecordList != null && !entityRecordList.isEmpty()) {
                    clearAppAbbr(entityRecordList);
                    exportEntityData.getTriggerConfigList().addAll(entityRecordList.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList()));
                }
            }

            if(exportEntityBody.isExportExternalForm()){
                //外置表单
                List<EntityRecord> entityRecordList = super.queryListRecord(SystemEntities.ExternalForm, String.format(" entityCode = %s ",entity.getEntityCode()), null, null, null);
                if (entityRecordList != null && !entityRecordList.isEmpty()) {
                    clearAppAbbr(entityRecordList);
                    exportEntityData.getExternalFormList().addAll(entityRecordList.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList()));
                }
            }
        }

        return exportEntityData;
    }

    public void clearAppAbbr(List<EntityRecord> entityRecordList){
        for (EntityRecord record : entityRecordList) {
            if(!record.getEntity().containsField("appAbbr")){
                return;
            }
            record.setFieldValue("appAbbr",null);
        }
    }


    @Transactional
    public List<String> importEntityData(InputStream inputStream) {
        String json = IoUtil.read(inputStream, "UTF-8");
        ExportEntityData exportEntityData = JSON.parseObject(json, ExportEntityData.class, JSONReader.Feature.SupportClassForName);
        return importEntityData(exportEntityData);
    }

    @Transactional
    public List<String> importEntityData(ExportEntityData exportEntityData) {
        if(exportEntityData == null || exportEntityData.getEntityList() == null){
            throw new ServiceException("导入数据格式不正确!");
        }
        MetadataManager metadataManager = pm.getMetadataManager();
        //检查数据是否可以导入
        List<String> errorLog = checkImportEntityData(exportEntityData);
        if(!errorLog.isEmpty()){
            return errorLog;
        }

        //开始导入
        List<ExportField> exportFieldList = new ArrayList<>();
        exportEntityData.getEntityList().stream().sorted(Comparator.comparing((ExportEntity::isDetailEntityFlag))).forEach(exportEntity -> {
            Entity entity = exportEntity.buildEntity();
            this.createEntity(entity, exportEntity.isDetailEntityFlag() ? metadataManager.getEntity(exportEntity.getMainEntityCode()).getName() : null);
            exportFieldList.addAll(exportEntity.getExportFieldList());
        });

        exportFieldList.forEach(exportField -> {
            Entity entity = metadataManager.getEntity(exportField.getEntityCode());
            if(entity.containsField(exportField.getName())){
                return;
            }
            Field field = exportField.buildField();
            field.setOwner(entity);
            if (field.getType().equals(FieldTypes.OPTION)) {
                List<OptionModel> oldOptionList = exportField.getOptionList();
                if (!EntityHelper.isSyncOptionField(field)) {
                    this.createOptionField(exportField.getEntityCode(), field
                            , oldOptionList.stream().map(optionModel -> new KeyValueEntry<>(optionModel.getLabel(), optionModel.getValue())).collect(Collectors.toList()));
                }
            } else if (field.getType().equals(FieldTypes.TAG)) {
                List<String> values = exportField.getTagList().stream().map(TagModel::getValue).collect(Collectors.toList());
                this.createTagField(exportField.getEntityCode(), field, values);
            } else {
                this.createPlainField(exportField.getEntityCode(), field);
                if(field.isNameFieldFlag()){
                    entity.setNameField(entity.getField(field.getName()));
                }
            }
        });
        exportEntityData.getFormLayoutList().forEach(map -> {
            EntityRecord record = super.newRecord(SystemEntities.FormLayout);
            EntityHelper.formatFieldValue(record,map);
            pm.importRecord(record);
        });
        exportEntityData.getLayoutConfigList().forEach(map -> {
            EntityRecord record = super.newRecord(SystemEntities.LayoutConfig);
            EntityHelper.formatFieldValue(record,map);
            pm.importRecord(record);
        });
        exportEntityData.getApprovalConfigList().forEach(map -> {
            EntityRecord configRecord = super.newRecord(SystemEntities.ApprovalConfig);
            EntityHelper.formatFieldValue(configRecord,map);

            Map<String, Object> flowMap = exportEntityData.getApprovalFlowMap().get(((JSONObject) map.get("approvalConfigId")).get("id"));
            EntityRecord approvalFlow = super.newRecord(SystemEntities.ApprovalFlow);
            EntityHelper.formatFieldValue(approvalFlow,flowMap);

            if(StrUtil.isNotBlank(configRecord.getFieldValue("wfProcDefId"))){
                FlowRelatedService metaRelatedService = pluginService.getMetaRelatedService();
                if(metaRelatedService != null){
                    String wfProcDefId = metaRelatedService.deployProcess(configRecord,approvalFlow);
                    approvalFlow.setFieldValue("wfProcDefId",wfProcDefId);
                    configRecord.setFieldValue("wfProcDefId",wfProcDefId);
                }
            }
            pm.importRecord(configRecord);
            pm.importRecord(approvalFlow);
        });
        exportEntityData.getReportConfigList().forEach(map -> {
            EntityRecord record = super.newRecord(SystemEntities.ReportConfig);
            EntityHelper.formatFieldValue(record,map);
            pm.importRecord(record);
        });
        exportEntityData.getTriggerConfigList().forEach(map -> {
            EntityRecord record = super.newRecord(SystemEntities.TriggerConfig);
            EntityHelper.formatFieldValue(record,map);
            pm.importRecord(record);
        });
        exportEntityData.getExternalFormList().forEach(map -> {
            EntityRecord record = super.newRecord(SystemEntities.ExternalForm);
            EntityHelper.formatFieldValue(record,map);
            pm.importRecord(record);
        });

        return errorLog;
    }

    public List<String> checkImportEntityData(ExportEntityData exportEntityData) {
        MetadataManager metadataManager = pm.getMetadataManager();
        List<Integer> entityCodeList = exportEntityData.getEntityList().stream().map(ExportEntity::getEntityCode).collect(Collectors.toList());

        List<String> errorLog = new ArrayList<>();
        //检测导入数据是否会有冲突
        exportEntityData.getEntityList().forEach(exportEntity -> {
            if(metadataManager.containsEntity(exportEntity.getEntityCode())){
                errorLog.add(String.format("实体[%s]的Code已存在: %s",exportEntity.getLabel(),exportEntity.getEntityCode()));
            }
            if(metadataManager.containsEntity(exportEntity.getName())){
                errorLog.add(String.format("实体[%s]的Name已存在: %s",exportEntity.getLabel(),exportEntity.getName()));
            }
            if(exportEntity.isDetailEntityFlag() && !metadataManager.containsEntity(exportEntity.getMainEntityCode())
                    && !entityCodeList.contains(exportEntity.getMainEntityCode())){
                errorLog.add(String.format("明细实体[%s]的主实体不存在: %s",exportEntity.getLabel(),exportEntity.getMainEntityCode()));
            }

            exportEntity.getExportFieldList().forEach(exportField -> {
                if(exportField.getReferToCodeList() != null){
                    exportField.getReferToCodeList().forEach(code -> {
                        if(!metadataManager.containsEntity(code)
                                && !entityCodeList.contains(code)){
                            errorLog.add(String.format("实体[%s]导入失败,字段[%s]引用实体[code:%s]不存在",exportEntity.getLabel(),exportField.getLabel(),code));
                        }
                    });
                }
            });
        });
        return errorLog;
    }
}
