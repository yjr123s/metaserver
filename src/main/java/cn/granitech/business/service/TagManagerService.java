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
import cn.granitech.variantorm.pojo.TagModel;
import cn.granitech.web.pojo.KeyValueEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理多选字段的增删改查操作及缓存同步
 */

@Service
public class TagManagerService  extends BaseService {

    private final static String entityNameFld = "entityName";
    private final static String fieldNameFld = "fieldName";
    private final static String valueFld = "value";
    private final static String displayOrderFld = "displayOrder";

    @Autowired
    PersistenceManager persistenceManager;


    public MetadataManager getMetadataManager() {
        return persistenceManager.getMetadataManager();
    }

    @Transactional
    public boolean saveTagList(String entityName, String fieldName, List<String> tagList) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field optionField = entity.getField(fieldName);
        String realEntityName = EntityHelper.isSyncTagField(optionField) ? 
                optionField.getFieldViewModel().getTagSyncModel().getEntityName() : entityName;
        String realFieldName = EntityHelper.isSyncTagField(optionField) ? 
                optionField.getFieldViewModel().getTagSyncModel().getFieldName() : fieldName;
        String filter = String.format(" ( entityName = '%s') AND ( fieldName = '%s') ", realEntityName, realFieldName);
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.TagItem, filter, null, null, null);

        //编辑和删除
        List<String> oldValueList = new ArrayList<>();
        for (EntityRecord entityRecord : entityRecords) {
            String value = entityRecord.getFieldValue("value");
            if (tagList.contains(value)) {
                Integer oldDisplayOrder = entityRecord.getFieldValue("displayOrder");
                Integer displayOrder = tagList.indexOf(value);
                if (displayOrder.compareTo(oldDisplayOrder) != 0) {
                    entityRecord.setFieldValue("displayOrder", displayOrder);
                    super.updateRecord(entityRecord);
                }
                oldValueList.add(value);
            } else {
                super.deleteRecord(entityRecord.id());
            }
        }

        //新增
        tagList.stream().filter(tag -> !oldValueList.contains(tag)).forEach(tag -> {
            EntityRecord record = super.newRecord(SystemEntities.TagItem);
            record.setFieldValue("entityName", realEntityName);
            record.setFieldValue("fieldName", realFieldName);
            record.setFieldValue("value", tag);
            record.setFieldValue("displayOrder", tagList.indexOf(tag));
            super.saveOrUpdateRecord(null, record);
        });

        persistenceManager.getTagCacheManager().reloadTagsByField(realEntityName, realFieldName);
        return true;
    }

    public List<TagModel> getTagList(String entityName, String fieldName) {
        return persistenceManager.getTagCacheManager().getTags(entityName, fieldName);
    }

}
