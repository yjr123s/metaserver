package cn.granitech.business.service;

import cn.granitech.business.plugins.trigger.TriggerLock;
import cn.granitech.business.plugins.trigger.TriggerService;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.TransformHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.enumration.TriggerWhenEnum;
import cn.granitech.web.pojo.transform.FieldMapping;
import com.alibaba.fastjson2.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TransformService extends BaseService {


    @Resource
    PluginService pluginService;

    /**
     * 数据转化
     *
     * @param recordId    源数据id
     * @param transformId 转化配置id
     * @return
     */
    public ID transformRecord(ID recordId, ID transformId) {
        EntityRecord record = queryRecordById(transformId);
        if (record == null) {
            return null;
        }
        String sourceEntityName = record.getFieldValue("sourceEntity");
        String targetEntityName = record.getFieldValue("targetEntity");
        String fieldMapping = record.getFieldValue("fieldMapping");
        String backFill = record.getFieldValue("backfill");

        Entity sourceEntity = EntityHelper.getEntity(sourceEntityName);
        Entity targetEntity = EntityHelper.getEntity(targetEntityName);
        if (sourceEntity == null || targetEntity == null || StringUtils.isBlank(fieldMapping) || sourceEntity.getEntityCode() != recordId.getEntityCode()) {
            return null;
        }
        List<FieldMapping> fieldMappings = JSON.parseArray(fieldMapping, FieldMapping.class);
        Map<String, Object> transformMap = getTransformMap(recordId, targetEntityName, fieldMappings);

        EntityRecord entityRecord = super.newRecord(targetEntityName);
        EntityHelper.formatFieldValue(entityRecord, transformMap);
        ID createRecordId = super.createRecord(entityRecord);
        //执行触发器
        TriggerService triggerService = pluginService.getTriggerService();
        if (triggerService != null)
            triggerService.executeTrigger(TriggerWhenEnum.CREATE, entityRecord.id(), triggerService.getTriggerLock());

        if (StringUtils.isNotBlank(backFill)) {
            List<FieldMapping> backFillMappings = JSON.parseArray(backFill, FieldMapping.class);
            Map<String, Object> backFillMap = getTransformMap(createRecordId, sourceEntityName, backFillMappings);
            EntityRecord backFillRecord = super.newRecord(sourceEntityName);
            backFillMap.put(backFillRecord.getEntity().getIdField().getName(), recordId.toString());
            EntityHelper.formatFieldValue(backFillRecord, backFillMap);
            super.updateRecord(backFillRecord);
            //执行触发器
            if (triggerService != null) {
                TriggerLock triggerLock = triggerService.getTriggerLock();
                triggerLock.setUpdateDataCache(backFillMap);
                triggerLock.setSourceDataCache(entityRecord.getValuesMap());
                triggerService.executeTrigger(TriggerWhenEnum.UPDATE, recordId, triggerService.getTriggerLock());
            }
        }
        return createRecordId;
    }


    /**
     * 获取数据转化后的EntityRecord
     *
     * @param sourceId         源记录Id
     * @param targetEntity     目标实体
     * @param fieldMappingList 转化逻辑
     * @return 转化后的实体
     */
    public Map<String, Object> getTransformMap(ID sourceId, String targetEntity, List<FieldMapping> fieldMappingList) {
        Map<String, List<FieldMapping>> itemMap = fieldMappingList.stream().collect(Collectors.groupingBy(FieldMapping::getUpdateMode));

        //整理所有需要查询的数据，一次性查询数据库
        List<String> queryFieldList = TransformHelper.prepareQueryFields(itemMap);
        Map<String, Object> entityMap = super.queryMapById(sourceId, queryFieldList.toArray(new String[0]));
        Entity entity = EntityHelper.getEntity(targetEntity);
        return TransformHelper.prepareUpdateFieldMap(entity, entityMap, itemMap);
    }


    public EntityRecord saveRecord(String recordId, Map<String, Object> dataMap) {
        EntityRecord record = super.newRecord(SystemEntities.Transform);
        EntityHelper.formatFieldValue(record, dataMap);
        if(ID.isId(recordId)){
            record.setFieldValue(record.getEntity().getIdField().getName(), recordId);
        }
        ID id = super.saveOrUpdateRecord(!ID.isId(recordId) ? null : ID.valueOf(recordId), record);
        record.setFieldValue(record.getEntity().getIdField().getName(), id);
        return record;
    }

}
