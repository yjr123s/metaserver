package cn.granitech.business.service;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/10/14 12:31
 * @Version: 1.0
 */

import cn.granitech.util.CollectHelper;
import cn.granitech.util.DbHelper;
import cn.granitech.util.EntityHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.web.pojo.KeyValueEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理单选字段的增删改查操作及缓存同步
 */

@Service
public class OptionManagerService extends BaseService {

    private final static String entityNameFld = "entityName";
    private final static String fieldNameFld = "fieldName";
    private final static String labelFld = "label";
    private final static String valueFld = "value";
    private final static String displayOrderFld = "displayOrder";

    @Autowired
    PersistenceManager persistenceManager;

    public MetadataManager getMetadataManager() {
        return persistenceManager.getMetadataManager();
    }

    @Transactional
    public boolean saveOptionList(String entityName, String fieldName, List<KeyValueEntry<String, Integer>> optionList) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field optionField = entity.getField(fieldName);
        String realEntityName = EntityHelper.isSyncOptionField(optionField) ? optionField.getFieldViewModel().getOptionSyncModel().getEntityName():entityName;
        String realFieldName = EntityHelper.isSyncOptionField(optionField) ? optionField.getFieldViewModel().getOptionSyncModel().getFieldName():fieldName;

        List<Integer> valueList = optionList.stream().map(KeyValueEntry::getValue).collect(Collectors.toList());

        String filter = String.format(" ( entityName = '%s') AND ( fieldName = '%s') ", realEntityName,realFieldName);
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.OptionItem, filter, null, null, null);

        //编辑和删除
        List<Integer> oldValueList = new ArrayList<>();
        for (EntityRecord entityRecord : entityRecords) {
            Integer value = entityRecord.getFieldValue("value");
            String label = entityRecord.getFieldValue("label");
            if (valueList.contains(value)) {
                Integer oldDisplayOrder = entityRecord.getFieldValue("displayOrder");
                Integer displayOrder = valueList.indexOf(value);
                int index = valueList.indexOf(value);
                String newLabel = optionList.get(index).getKey();
                if (!label.equals(newLabel) || !displayOrder.equals(oldDisplayOrder)) {
                    entityRecord.setFieldValue("label", newLabel);
                    entityRecord.setFieldValue("displayOrder", displayOrder);
                    super.updateRecord(entityRecord);
                }
                oldValueList.add(value);
            } else {
                super.deleteRecord(entityRecord.id());
            }
        }

        //新增
        optionList.stream().filter(keyValueEntry -> !oldValueList.contains(keyValueEntry.getValue())).forEach(keyValueEntry -> {
            EntityRecord record = super.newRecord(SystemEntities.OptionItem);
            record.setFieldValue("entityName", realEntityName);
            record.setFieldValue("fieldName", realFieldName);
            record.setFieldValue("label", keyValueEntry.getKey());
            record.setFieldValue("value", keyValueEntry.getValue());
            record.setFieldValue("displayOrder", valueList.indexOf(keyValueEntry.getValue()));
            super.saveOrUpdateRecord(null, record);
        });


        reloadOptionsByField(realEntityName, realFieldName);

        return true;
    }

    /**
     * 加载选项缓存
     *
     * @param entityName 实体名称
     * @param fieldName  字段名称
     */
    public void reloadOptionsByField(String entityName, String fieldName) {
        persistenceManager.getOptionCacheManager().reloadOptionsByField(entityName, fieldName);
    }


    /**
     * 单选项是否可以被删除
     *
     * @param entityName 实体名称
     * @param fieldName  字段名称
     * @param value      值
     * @return
     */
    public boolean optionCanBeDeleted(String entityName, String fieldName, String value) {
        //检查选项同步字段的多个相关实体！！
        List<Map<String, String>> fieldMapList = EntityHelper.getSyncOptionFieldList(getMetadataManager(), entityName, fieldName);
        for (Map<String, String> fieldMap : fieldMapList) {
            String relatedEntityName = fieldMap.get("entityName");
            String relatedFieldName = fieldMap.get("fieldName");
            List<EntityRecord> entityRecords = super.queryListRecord(relatedEntityName,
                    String.format("%s = %s", relatedFieldName, value),
                    null, null, new Pagination(1, 1), relatedFieldName);
            if (entityRecords != null && !entityRecords.isEmpty()) {
                return false;
            }
        }

        return true;
    }


    @Transactional
    public List<OptionModel> getOptionList(String entityName, String fieldName) {
        return persistenceManager.getOptionCacheManager().getOptions(entityName, fieldName);
    }

    @Transactional
    public List<OptionModel> getStatusList(String statusFieldName) {
        return persistenceManager.getOptionCacheManager().getStatuses(statusFieldName);
    }

}
