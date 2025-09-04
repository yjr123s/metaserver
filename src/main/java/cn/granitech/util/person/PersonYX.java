package cn.granitech.util.person;

import cn.granitech.aop.annotation.CrudAspectAnnotation;
import cn.granitech.business.plugins.expand.SaveAspectService;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.NotificationService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.CollectHelper;
import cn.granitech.util.EntityHelper;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.enumration.EntityExtraAttrEnum;
import cn.granitech.web.pojo.application.SystemSetting;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class PersonYX {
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



    @Transactional(propagation = Propagation.NESTED)
    @CrudAspectAnnotation(SaveAspectService.class)
    public void saveRecordList(String entityName,   List<Map<String, Object>> dataMapList) {
        String recordId = null;
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        for (Map<String, Object> dataMap : dataMapList) {
            EntityRecord entityRecord = crudService.newRecord(entityName);
            EntityHelper.formatFieldValue(entityRecord, dataMap);
            recordId = crudService.create(entityRecord).toString();
            for (Entity detailEntity : entity.getDetailEntitySet()) {
                if (!dataMap.containsKey(detailEntity.getName())) {
                    continue;
                }

                String idFieldName = detailEntity.getIdField().getName();

                String filter = String.format(" [%s] = :entityId ", detailEntity.getMainDetailField().getName());
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("entityId", recordId);

                List<EntityRecord> recordList = crudService.queryListRecord(detailEntity.getName(), filter, paramMap, null, null, idFieldName);
                List<Map<String, Object>> detailList = (List<Map<String, Object>>) dataMap.get(detailEntity.getName());
                setDisplayOrder(detailEntity,detailList);
                for (Map<String, Object> detail : detailList) {
                    detail.put(detailEntity.getMainDetailField().getName(), recordId);
                    crudService.saveRecord(detailEntity.getName(), (String) detail.get(idFieldName), detail);
                }
                List<String> idList = detailList.stream().map(detail -> (String) detail.get(idFieldName)).collect(Collectors.toList());
                for (EntityRecord record : recordList) {
                    if (!idList.contains(record.getFieldValue(idFieldName))) {
                        crudService.delete(record.getFieldValue(idFieldName));
                    }
                }
            }

        }

    }
    private void setDisplayOrder(Entity detailEntity, List<Map<String, Object>> detailList) {
        if (detailList == null || detailList.isEmpty()) {
            return;
        }
        String displayOrderField = EntityExtraAttrEnum.DISPLAY_ORDER_FIELD.getAttribute(detailEntity);
        if (displayOrderField == null || !detailEntity.containsField(displayOrderField)) {
            return;
        }
        List<BigDecimal> displayOrderList = detailList.stream().map(map -> {
            if (map.get(displayOrderField) == null) {
                return null;
            }
            Number number = (Number) map.get(displayOrderField);
            return BigDecimal.valueOf(number.doubleValue());
        }).collect(Collectors.toList());
        CollectHelper.buildDisplayOrder(displayOrderList,detailEntity.getField(displayOrderField).getFieldViewModel().getPrecision());

        for (int i = 0; i < detailList.size(); i++) {
            detailList.get(i).put(displayOrderField, displayOrderList.get(i));
        }
    }



    public void deleteRecord(String entityName, String filter) {
        List<EntityRecord> entityRecords = crudService.queryListRecord(entityName, filter, null, null, null);
        for (EntityRecord entityRecord : entityRecords){
            crudService.deleteRecord(entityRecord.id());
        }

    }
}
