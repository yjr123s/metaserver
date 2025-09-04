package cn.granitech.util;

import cn.granitech.exception.ServiceException;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.variantorm.util.MDHelper;
import cn.granitech.web.enumration.BuiltInEntityEnum;
import cn.granitech.web.enumration.FieldExtraAttrEnum;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/8/8 10:36
 * @Description: 实体相关工具类
 */

public class EntityHelper {

    private static final Logger log = LoggerFactory.getLogger(EntityHelper.class);

    private EntityHelper() {
    }

    public static final String FIELD_NAME = "fieldName";
    public static final String FIELD_LABEL = "fieldLabel";
    public static final String REFERENCE_NAME = "referenceName";
    public static final String FIELD_TYPE = "fieldType";
    public static final String IS_NULLABLE = "isNullable";
    public static final String IS_NAME_FIELD = "isNameField";
    public static final String IS_UPDATABLE = "isUpdatable";
    public static final String IS_CREATABLE = "isCreatable";
    public static final String IS_RESERVED = "isReserved";
    public static final String IS_UNIQUE = "isUnique";

    /**
     * 获取内置实体
     *
     * @return
     */
    public static List<Entity> getBuiltInEntityList() {
        List<Entity> builtInEntity = new ArrayList<>();
        PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);
        for (BuiltInEntityEnum builtInEntityEnum : BuiltInEntityEnum.values()) {
            Entity entity = pm.getMetadataManager().getEntity(builtInEntityEnum.getEntityCode());
            builtInEntity.add(entity);
        }
        return builtInEntity;
    }


    /**
     * 获取自定义的实体
     *
     * @return
     */
    public static List<Entity> getCustomEntityList() {
        PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);
        return pm.getMetadataManager().getEntitySet().stream()
                .filter(entity ->!SystemEntities.isSystemEntity(entity.getName()) && !SystemEntities.isInternalEntity(entity.getName()))
                .collect(Collectors.toList());
    }


    /**
     * 通过实体名称获取实体
     *
     * @param entityName
     * @return
     */
    public static Entity getEntity(String entityName) {
        PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);
        return pm.getMetadataManager().getEntity(entityName);
    }

    /**
     * 通过实体code获取实体
     *
     * @param entityCode
     * @return
     */
    public static Entity getEntity(int entityCode) {
        PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);
        return pm.getMetadataManager().getEntity(entityCode);
    }


    /**
     * 获取字段参数的map
     *
     * @param field 字段
     * @return
     */
    public static Map<String, Object> field2Map(Field field) {
        return field2Map(field, null);
    }


    /**
     * 获取字段参数的map
     *
     * @param field          字段
     * @param referenceField
     * @return
     */
    public static Map<String, Object> field2Map(Field field, Field referenceField) {
        Map<String, Object> map = new HashMap<>();
        map.put(FIELD_NAME, (referenceField != null ? referenceField.getName() + "." : "") + field.getName());
        map.put(FIELD_LABEL, (referenceField != null ? referenceField.getLabel() + "." : "") + field.getLabel());
        //引用类型 增加引用名称
        if (field.getType().equals(FieldTypes.REFERENCE) || field.getType().equals(FieldTypes.REFERENCELIST)) {
            map.put(REFERENCE_NAME, field.getReferTo().iterator().next().getName());
        }
        map.put(FIELD_TYPE, field.getType().getName());
        map.put(IS_NULLABLE, field.isNullable());
        map.put(IS_NAME_FIELD, field.isNameFieldFlag());
        map.put(IS_UPDATABLE, field.isUpdatable());
        map.put(IS_CREATABLE, field.isCreatable());
        map.put(IS_RESERVED, MDHelper.isReservedField(field));
        map.put(IS_UNIQUE, field.getFieldViewModel() != null && field.getFieldViewModel().getUniqueness() != null && field.getFieldViewModel().getUniqueness());

        return map;
    }

    /**
     * 格式化entityRecord的值
     *
     * @param entityRecord
     * @param dataMap
     * @return
     */
    public static void formatFieldValue(EntityRecord entityRecord, Map<String, Object> dataMap) {
        Entity entity = entityRecord.getEntity();
        for (String dataKey : dataMap.keySet()) {
            if (!entity.containsField(dataKey)) {
                continue;
            }
            Field field = entity.getField(dataKey);
            try {
                Object value = dataMap.get(dataKey);
                FieldType type = field.getType();
                if(value instanceof JSONObject){
                    value = JSON.parseObject(JSON.toJSONString(value),field.getType().getValueClass());
                }else if(value instanceof JSONArray){
                    value = JSON.parseArray(JSON.toJSONString(value),field.getType().getValueClass());
                }else if (value instanceof Long && ( type.getName().equals("Date") || type.getName().equals("DateTime"))){
                    value = new Date((Long)value);
                }
                entityRecord.setFieldValue(field.getName(), field.getType().fromJson(value));
            } catch (Exception e) {
                log.info("字段{}格式化错误！", dataKey, e);
                throw new ServiceException("字段转化错误，请查看日志！");
            }
        }
    }


    /**
     * 获取被修改的map
     *
     * @param newMap
     * @param oldMap
     * @return
     */
    public static Map<String, Object> getUpdateMap(Entity entity, Map<String, Object> newMap, Map<String, Object> oldMap) {
        Map<String, Object> updateMap = new HashMap<>();
        for (String key : newMap.keySet()) {
            if (!oldMap.containsKey(key)) {
                updateMap.put(key, newMap.get(key));
                continue;
            }
            FieldType fieldType = entity.getField(key).getType();
            Object oldValue = oldMap.get(key);
            Object newValue = newMap.get(key);
            if(fieldType == FieldTypes.AREASELECT){
                oldValue = FieldTypes.AREASELECT.fromJson(oldValue);
            }
            if (!Objects.equals(JSON.toJSONString(oldValue), JSON.toJSONString(newValue))) {
                updateMap.put(key, newValue);
            }
        }
        return updateMap;
    }

    public static Boolean isSyncOptionField(Field field) {
        if (field.getFieldViewModel() == null) {
            return false;
        }

        if (field.getFieldViewModel().getOptionSyncModel() == null) {
            return false;
        }

        return !field.getFieldViewModel().getOptionSyncModel().isNull();
    }

    public static Boolean isSyncTagField(Field field) {
        if (field.getFieldViewModel() == null) {
            return false;
        }

        if (field.getFieldViewModel().getTagSyncModel() == null) {
            return false;
        }

        return !field.getFieldViewModel().getTagSyncModel().isNull();
    }

    public static List<Map<String, String>> getSyncOptionFieldList(MetadataManager metadataManager,
                                                                   String entityName, String optionFieldName) {
        List<Map<String, String>> resultList = new ArrayList<>();
        Entity entity = metadataManager.getEntity(entityName);
        Field optionField = entity.getField(optionFieldName);

        String realEntityName = entityName;
        String realFieldName = optionFieldName;
        if (isSyncOptionField(optionField)) {
            realEntityName = optionField.getFieldViewModel().getOptionSyncModel().getEntityName();
            realFieldName = optionField.getFieldViewModel().getOptionSyncModel().getFieldName();
        } else {
            resultList.add(new HashMap<String, String>() {{
                put("entityName", entityName);
                put("fieldName", optionFieldName);
            }});
        }

        for (Entity ett : metadataManager.getEntitySet()) {
            for (Field fld : ett.getFieldSet()) {
                if (fld.getType() != FieldTypes.OPTION) {
                    continue;
                }

                if (isSyncOptionField(fld)) {
                    OptionSyncModel osModel = fld.getFieldViewModel().getOptionSyncModel();
                    if (realEntityName.equals(osModel.getEntityName()) && realFieldName.equals(osModel.getFieldName())) {
                        Map<String, String> mapObj = new HashMap<>();
                        mapObj.put("entityName", ett.getName());
                        mapObj.put("fieldName", fld.getName());
                        resultList.add(mapObj);
                    }
                }
            }
        }

        return resultList;
    }

    public static List<Map<String, String>> getReferenceEntityList(MetadataManager mdm, String entityName, boolean systemEntityIncluded) {
        List<Map<String, String>> resultList = new ArrayList<>();
        mdm.getEntitySet().forEach(entity -> {
            if (entity.isDetailEntityFlag()) {
                return;
            }

            entity.getFieldSet().forEach(field -> {
                if (field.getType() != FieldTypes.REFERENCE) {
                    return;
                }
                if (field.getReferTo().isEmpty()) {
                    return;
                }
                Entity reference = field.getReferTo().iterator().next();
                if (!reference.getName().equals(entityName)) {
                    return;
                }
                if (!systemEntityIncluded && SystemEntities.isSystemEntity(reference.getName())) {
                    return;
                }

                Map<String, String> entityMap = new HashMap<>();
                entityMap.put("entityName", entity.getName());
                entityMap.put("entityCode", entity.getEntityCode().toString());
                entityMap.put("label", String.format("%s(%s)", entity.getLabel(), field.getLabel()));
                entityMap.put("entityLabel", entity.getLabel());
                entityMap.put("fieldName", field.getName());
                entityMap.put("isReferenced", "1");
                resultList.add(entityMap);
            });
        });

        return resultList;
    }

    /**
     * 根据应用名称获取实体集合
     * @param appAbbr 应用名称(为空查询所有实体,为 NOT_APP 查询非应用实体,其他 查询对应的应用实体)
     * @return
     */
    public static Collection<Entity> getEntitySet(String appAbbr){
        PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);
        if(StrUtil.isBlank(appAbbr)){
            return pm.getMetadataManager().getEntitySet();
        }else if(appAbbr.equals("NOT_APP")){
            return pm.getMetadataManager().getPublishedEntitySet();
        }else{
            return pm.getMetadataManager().getAppEntitySet(appAbbr);
        }
    }

    public static Boolean isReferTo(Field field, String entityName) {
        if (field.getType().equals(FieldTypes.REFERENCE)) {
            Entity refEntity = field.getReferTo().iterator().next();
            return entityName.equals(refEntity.getName());
        }

        return false;
    }

    /**
     * 获取实体字段（可以直接获取引用实体的字段）
     * 例： entity传入 user实体 ，字段传入 departmentId.departmentName
     *     最终获取到的就是 部门下的部门名称字段
     * @param entity
     * @param fieldName
     * @return
     */
    public static Field getEntityField(Entity entity, String fieldName) {
        if (StringUtils.isBlank(fieldName)) {
            return null;
        }
        String[] fields = fieldName.split("\\.");
        Entity mainEntity = entity;

        for (int i = 0; i < fields.length - 1; i++) {
            if (!mainEntity.containsField(fields[i])) {
                return null;
            }
            Field field = mainEntity.getField(fields[i]);
            if (!field.getType().equals(FieldTypes.REFERENCE)) {
                return null;
            }
            mainEntity = field.getReferTo().iterator().next();
        }
        if (mainEntity.containsField(fields[fields.length - 1])) {
            return mainEntity.getField(fields[fields.length - 1]);
        }
        return null;
    }

  /**
     * 获取实体字段label（可以直接获取引用实体的字段）
     * @param entity
     * @param fieldName
     * @return
     */
    public static String getEntityFieldLabel(Entity entity, String fieldName) {
        StringBuffer label = new StringBuffer();
        if (StringUtils.isBlank(fieldName)) {
            return null;
        }
        String[] fields = fieldName.split("\\.");
        Entity mainEntity = entity;

        for (int i = 0; i < fields.length - 1; i++) {
            if (!mainEntity.containsField(fields[i])) {
                return null;
            }
            Field field = mainEntity.getField(fields[i]);
            if (!field.getType().equals(FieldTypes.REFERENCE)) {
                return null;
            }
            mainEntity = field.getReferTo().iterator().next();
            label.append(field.getLabel()).append('.');
        }
        if (mainEntity.containsField(fields[fields.length - 1])) {
            label.append(mainEntity.getField(fields[fields.length - 1]).getLabel());
            return label.toString();
        }
        return null;
    }



    /**
     * 获取记录的label
     * @param obj
     * @return
     */
    public static String getLabel(Object value){
        if(value == null){
            return "";
        }
        //字段格式化
        if (value instanceof Date) {
            value = DateUtil.format((java.util.Date) value, "yyyy-dd-mm hh:ss:mm");
        }else if(value instanceof IDName){
            value = ((IDName) value).getName();
        }else if(value instanceof List){
            Object first = ((List<?>) value).get(0);
            if(first instanceof IDName){
                value = ((List<IDName>) value).stream().map(IDName::getName).collect(Collectors.joining(","));
            }else if(first instanceof String){
                value = ((List<String>) value).stream().collect(Collectors.joining("-"));
            }else if(first instanceof UploadItem){
                value  = ((List<UploadItem>) value).stream().map(UploadItem::getName).collect(Collectors.joining(","));
            }
        }else if(value instanceof Boolean){
            value = ((Boolean)value)?"是":"否";
        }else if(value instanceof OptionModel){
            value = ((OptionModel)value).getLabel();
        }else if(value instanceof UploadItem[]){
            value  = Arrays.stream((UploadItem[])value).map(UploadItem::getName).collect(Collectors.joining(","));
        }else if(value instanceof String){
            String LAT_LON_NAME_PATTERN = "^-?(\\d{1,3})(\\.\\d+)?,-?(\\d{1,2})(\\.\\d+)?,[\\w\\u4e00-\\u9fa5\\s]+$";
            if (((String) value).matches(LAT_LON_NAME_PATTERN)) {
                value = ((String) value).substring(((String) value).lastIndexOf(",") + 1);
            }
        }
        return String.valueOf(value);
    }


    public static void clearOnlyUpdateByTriggerField(String entityName,Map<String, Object> dataMap){
        PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);
        pm.getMetadataManager().getEntity(entityName).getFieldSet().forEach(field -> {
            String flag = FieldExtraAttrEnum.ONLY_UPDATE_BY_TRIGGER.getAttribute(field);
            if(Boolean.parseBoolean(flag)){
                dataMap.remove(field.getName());
            }
        });
    }

}
