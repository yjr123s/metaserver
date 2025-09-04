package cn.granitech.business.service.cache;

import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.cache.TagCacheManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.TagModel;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/11/16 12:11
 * @Version: 1.0
 */

public class TagCacheManagerImpl implements TagCacheManager {


    private final PersistenceManager pm;
    private final Map<String, List<TagModel>> tagsMap = new HashMap<>();

    private final static String JOINT_MARK = "_";

    public TagCacheManagerImpl(PersistenceManager pm) {
        this.pm = pm;
    }

    private Boolean isSyncTagField(Field field) {
        if (field.getFieldViewModel() == null) {
            return false;
        }

        if (field.getFieldViewModel().getTagSyncModel() == null) {
            return false;
        }

        return !field.getFieldViewModel().getTagSyncModel().isNull();
    }

    @Override
    public synchronized void loadAllTags() {
        List<EntityRecord> recordList = pm.createRecordQuery().query(SystemEntities.TagItem, null, null,
                "[entityName], [fieldName], [displayOrder]", null);
        for (EntityRecord record : recordList) {
            String entityName = (String) record.getFieldValue("entityName");
            String fieldName = (String) record.getFieldValue("fieldName");
            String value = (String) record.getFieldValue("value");
            Integer displayOrder = (Integer) record.getFieldValue("displayOrder");

            String mapKey = entityName + JOINT_MARK + fieldName;
            TagModel tagModel = new TagModel(value, displayOrder);
            if (tagsMap.containsKey(mapKey)) {
                tagsMap.get(mapKey).add(tagModel);
            } else {
                List<TagModel> newTMList = new ArrayList<>();
                newTMList.add(tagModel);
                tagsMap.put(mapKey, newTMList);
            }
        }
    }

    @Override
    public synchronized void reloadTagsByField(String entityName, String fieldName) {
        String realEntityName = entityName;
        String realFieldName = fieldName;
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field tagField = entity.getField(fieldName);
        if (isSyncTagField(tagField)) {
            realEntityName = tagField.getFieldViewModel().getTagSyncModel().getEntityName();
            realFieldName = tagField.getFieldViewModel().getTagSyncModel().getFieldName();
        }
        tagsMap.remove(realEntityName + JOINT_MARK + realFieldName);

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("entityName", realEntityName);
        paramMap.put("fieldName", realFieldName);
        
        List<EntityRecord> recordList = pm.createRecordQuery().query(SystemEntities.TagItem,
                "([entityName] = :entityName) and ([fieldName] = :fieldName)", paramMap,
                "[entityName], [fieldName], [displayOrder]", null);
        for (EntityRecord record : recordList) {
            String value = (String) record.getFieldValue("value");
            Integer displayOrder = (Integer) record.getFieldValue("displayOrder");

            String mapKey = realEntityName + JOINT_MARK + realFieldName;
            TagModel tagModel = new TagModel(value, displayOrder);
            if (tagsMap.containsKey(mapKey)) {
                tagsMap.get(mapKey).add(tagModel);
            } else {
                List<TagModel> newTMList = new ArrayList<>();
                newTMList.add(tagModel);
                tagsMap.put(mapKey, newTMList);
            }
        }
    }

    @Override
    public List<TagModel> getTags(String entityName, String fieldName) {
        if (tagsMap.isEmpty()) {
            loadAllTags();
        }

        String mapKey = entityName + JOINT_MARK + fieldName;
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field tagField = entity.getField(fieldName);
        if (isSyncTagField(tagField)) {
            mapKey = tagField.getFieldViewModel().getTagSyncModel().getEntityName() + JOINT_MARK +
                    tagField.getFieldViewModel().getTagSyncModel().getFieldName();
        }
        if (!tagsMap.containsKey(mapKey)) {
            reloadTagsByField(entityName, fieldName);
        }

        return tagsMap.containsKey(mapKey) ? tagsMap.get(mapKey) : new ArrayList<>();
    }

}
