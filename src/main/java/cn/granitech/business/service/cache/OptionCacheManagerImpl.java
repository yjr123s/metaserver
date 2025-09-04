package cn.granitech.business.service.cache;

import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.cache.OptionCacheManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.variantorm.pojo.OptionModel;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/11/12 16:08
 * @Version: 1.0
 */
public class OptionCacheManagerImpl implements OptionCacheManager {

    private final PersistenceManager pm;

    private final Map<String, List<OptionModel>> optionsMap = new HashMap<>();
    private final Map<String, List<OptionModel>> statusesMap = new HashMap<>();

    private final static String JOINT_MARK = "_";


    public OptionCacheManagerImpl(PersistenceManager pm) {
        this.pm = pm;
    }

    @Override
    public synchronized void loadAllOptions() {
        optionsMap.clear();
        List<EntityRecord> recordList = pm.createRecordQuery().query(SystemEntities.OptionItem, null, null,
                "[entityName], [fieldName], [displayOrder]", null);
        for (EntityRecord record : recordList) {
            String entityName = (String) record.getFieldValue("entityName");
            String fieldName = (String) record.getFieldValue("fieldName");
            Integer value = (Integer) record.getFieldValue("value");
            String label = (String) record.getFieldValue("label");
            Integer displayOrder = (Integer) record.getFieldValue("displayOrder");

            String mapKey = entityName + JOINT_MARK + fieldName;
            OptionModel optionModel = new OptionModel(value, label, displayOrder);
            if (optionsMap.containsKey(mapKey)) {
                optionsMap.get(mapKey).add(optionModel);
            } else {
                List<OptionModel> newOMList = new ArrayList<>();
                newOMList.add(optionModel);
                optionsMap.put(mapKey, newOMList);
            }
        }
    }

    @Override
    public synchronized void reloadOptionsByField(String entityName, String fieldName) {
        String realEntityName = entityName;
        String realFieldName = fieldName;
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field optionField = entity.getField(fieldName);
        if (isSyncOptionField(optionField)) {
            realEntityName = optionField.getFieldViewModel().getOptionSyncModel().getEntityName();
            realFieldName = optionField.getFieldViewModel().getOptionSyncModel().getFieldName();
        }
        optionsMap.remove(realEntityName + JOINT_MARK + realFieldName);

        Map<String, Object> paramMap = new HashMap<String, Object>();
        paramMap.put("entityName", realEntityName);
        paramMap.put("fieldName", realFieldName);

        List<EntityRecord> recordList = pm.createRecordQuery().query(SystemEntities.OptionItem,
                "([entityName] = :entityName) and ([fieldName] = :fieldName)", paramMap,
                "[entityName], [fieldName], [displayOrder]", null);
        for (EntityRecord record : recordList) {
            Integer value = (Integer) record.getFieldValue("value");
            String label = (String) record.getFieldValue("label");
            Integer displayOrder = (Integer) record.getFieldValue("displayOrder");

            String mapKey = realEntityName + JOINT_MARK + realFieldName;
            OptionModel optionModel = new OptionModel(value, label, displayOrder);
            if (optionsMap.containsKey(mapKey)) {
                optionsMap.get(mapKey).add(optionModel);
            } else {
                List<OptionModel> newOMList = new ArrayList<>();
                newOMList.add(optionModel);
                optionsMap.put(mapKey, newOMList);
            }
        }
    }

    @Override
    public List<OptionModel> getOptions(String entityName, String fieldName) {
        if (optionsMap.isEmpty()) {
            loadAllOptions();
        }

        String mapKey = entityName + JOINT_MARK + fieldName;
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field optionField = entity.getField(fieldName);
        if (isSyncOptionField(optionField)) {
            mapKey = optionField.getFieldViewModel().getOptionSyncModel().getEntityName() + JOINT_MARK +
                optionField.getFieldViewModel().getOptionSyncModel().getFieldName();
        }
        if (!optionsMap.containsKey(mapKey)) {
            reloadOptionsByField(entityName, fieldName);
        }

        return optionsMap.containsKey(mapKey) ? optionsMap.get(mapKey) : new ArrayList<>();
    }

    private Boolean isSyncOptionField(Field field) {
        if (field.getFieldViewModel() == null) {
            return false;
        }

        if (field.getFieldViewModel().getOptionSyncModel() == null) {
            return false;
        }

        return !field.getFieldViewModel().getOptionSyncModel().isNull();
    }

    @Override
    public synchronized void loadAllStatuses() {
        statusesMap.clear();

        List<EntityRecord> recordList = pm.createRecordQuery().query(SystemEntities.StatusItem, null, null,
                "[fieldName], [displayOrder]", null);
        for (EntityRecord record : recordList) {
            String fieldName = record.getFieldValue("fieldName");
            Integer value = record.getFieldValue("value");
            String label = record.getFieldValue("label");
            Integer displayOrder = record.getFieldValue("displayOrder");
            OptionModel optionModel = new OptionModel(value, label, displayOrder);

            List<OptionModel> statusList = statusesMap.computeIfAbsent(fieldName, k -> new ArrayList<OptionModel>());
            statusList.add(optionModel);
        }
    }

    @Override
    public List<OptionModel> getStatuses(String statusFieldName) {
        if (statusesMap.size() <= 0) {
            loadAllStatuses();
        }

        return statusesMap.containsKey(statusFieldName) ? statusesMap.get(statusFieldName) : new ArrayList<>();
    }

}
