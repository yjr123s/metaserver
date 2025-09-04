package cn.granitech.util;

import cn.granitech.util.aviator.AviatorUtils;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.cache.OptionCacheManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.pojo.transform.FieldMapping;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 记录转化工具类
 */
public class TransformHelper {

    private static final Logger log = LoggerFactory.getLogger(TransformHelper.class);

    private static final String VALUE = "value";

    /**
     * 修改前记录标识
     * 计算公式使用
     */
    private static final String SOURCE_RECORD = "OR";

    /**
     * 获取更新字段集合
     *
     * @return
     */
    public static Map<String, Object> prepareUpdateFieldMap(Entity entity, Map<String, Object> entityMap, Map<String, List<FieldMapping>> itemMap) {
        //整理更新内容
        Map<String, Object> updateFieldMap = new HashMap<>();
        //根据 公式 更新
        updateForCompileFields(itemMap.get(FieldMapping.FOR_COMPILE), entityMap, updateFieldMap);
        //根据 字段值 更新
        updateForFieldFields(entity, itemMap.get(FieldMapping.FOR_FIELD), entityMap, updateFieldMap);
        //根据 固定值 更新
        updateForFixedFields(itemMap.get(FieldMapping.TO_FIXED), entity, updateFieldMap);
        //字段置空
        updateToNullFields(itemMap.get(FieldMapping.TO_NULL), updateFieldMap);
        return updateFieldMap;
    }

    /**
     * 计算公式-》修改字段
     */
    private static void updateForCompileFields(List<FieldMapping> fieldMappingList, Map<String, Object> entityMap, Map<String, Object> updateFieldMap) {
        if (fieldMappingList != null) {
            for (FieldMapping fieldMapping : fieldMappingList) {
                try {
                    Object eval = AviatorUtils.eval(fieldMapping.getSourceField(), entityMap);
                    updateFieldMap.put(fieldMapping.getTargetField(), eval);
                }catch (Exception e){
                    log.error("计算公式转化异常，SourceField：{},TargetField：{}", fieldMapping.getTargetField(), fieldMapping.getSourceField());
                }
            }
        }
    }

    /**
     * 字段值-》修改字段
     */
    private static void updateForFieldFields(Entity entity, List<FieldMapping> fieldMappingList, Map<String, Object> entityMap, Map<String, Object> updateFieldMap) {
        if (fieldMappingList != null) {
            fieldMappingList.forEach(fieldMapping -> {
                if (!entity.containsField(fieldMapping.getTargetField())) {
                    return;
                }
                try {
                    if (entity.getField(fieldMapping.getTargetField()).getType() == FieldTypes.OPTION) {
                        OptionCacheManager optionCacheManager = SpringHelper.getBean(PersistenceManager.class).getOptionCacheManager();
                        List<OptionModel> options = optionCacheManager.getOptions(entity.getName(), fieldMapping.getTargetField());
                        if (CollUtil.isEmpty(options)) {
                            return;
                        }
                        Object sourceValue = entityMap.get(fieldMapping.getSourceField());
                        if (ObjectUtil.isNull(sourceValue)) {
                            return;
                        }
                        String labelValue = sourceValue instanceof OptionModel ? ((OptionModel) sourceValue).getLabel() : sourceValue.toString();
                        for (OptionModel option : options) {
                            if (option.getLabel().equals(labelValue)) {
                                updateFieldMap.put(fieldMapping.getTargetField(), option.getValue());
                                break;
                            }
                        }
                    } else {
                        updateFieldMap.put(fieldMapping.getTargetField(), entityMap.get(fieldMapping.getSourceField()));
                    }
                } catch (Exception e) {
                    log.error("字段值转化异常，SourceField：{},TargetField：{}", fieldMapping.getTargetField(), fieldMapping.getSourceField());
                }
            });

        }
    }

    /**
     * 固定值-》修改字段
     */
    private static void updateForFixedFields(List<FieldMapping> fieldMappingList, Entity entity, Map<String, Object> updateFieldMap) {
        if (fieldMappingList != null) {
            fieldMappingList.forEach(fieldMapping -> {
                try {
                    if (!entity.containsField(fieldMapping.getTargetField().trim())) {
                        return;
                    }
                    Field field = entity.getField(fieldMapping.getTargetField().trim());
                    //特殊类型需要特殊处理
                    if (field.getType().equals(FieldTypes.REFERENCE)) {
                        IDName idName = JsonHelper.readJsonValue(fieldMapping.getSourceField(), IDName.class);
                        updateFieldMap.put(fieldMapping.getTargetField(), idName.getId().getId());
                    } else if (field.getType().equals(FieldTypes.OPTION)) {
                        Map<String, Object> optionMap = JsonHelper.readJsonValue(fieldMapping.getSourceField(), Map.class);
                        updateFieldMap.put(fieldMapping.getTargetField(), optionMap.get(VALUE));
                    } else if (field.getType().equals(FieldTypes.TAG)) {
                        List<Map<String, Object>> tagList = JsonHelper.readJsonValue(fieldMapping.getSourceField(), List.class);
                        String tag = tagList.stream().map(map -> (String) map.get(VALUE)).collect(Collectors.joining(","));
                        updateFieldMap.put(fieldMapping.getTargetField(), tag);
                    } else {
                        updateFieldMap.put(fieldMapping.getTargetField(), field.getType().fromJson(fieldMapping.getSourceField()));
                    }
                } catch (Exception e) {
                    log.error("固定值转化异常，SourceField：{},TargetField：{}", fieldMapping.getTargetField(), fieldMapping.getSourceField());
                }
            });
        }
    }

    /**
     * 置空-》修改字段
     */
    private static void updateToNullFields(List<FieldMapping> items, Map<String, Object> updateFieldMap) {
        if (items != null) {
            items.forEach(item -> updateFieldMap.put(item.getTargetField(), null));
        }
    }

    /**
     * 整理所有需要查询的数据，一次性查询数据库
     *
     * @return
     */
    public static List<String> prepareQueryFields(Map<String, List<FieldMapping>> itemMap) {
        List<String> queryFieldList = new ArrayList<>();
        setCompileFields(itemMap.get(FieldMapping.FOR_COMPILE), queryFieldList);
        setForFields(itemMap.get(FieldMapping.FOR_FIELD), queryFieldList);
        if (CollectionUtils.isEmpty(queryFieldList)) {
            return Collections.EMPTY_LIST;
        }
        return queryFieldList.stream().map(field -> field.startsWith(SOURCE_RECORD) ? field.substring(SOURCE_RECORD.length() + 1) : field).distinct().collect(Collectors.toList());
    }

    /**
     * 计算公式—>查询字段
     */
    private static void setCompileFields(List<FieldMapping> forCompileList, List<String> queryFieldList) {
        if (forCompileList != null) {
            Set<String> variableSet = new HashSet<>();
            for (FieldMapping fieldMapping : forCompileList) {
                variableSet.addAll(RegexHelper.getVariableSet(fieldMapping.getSourceField(), RegexHelper.BRACE));
            }
            queryFieldList.addAll(variableSet);
        }
    }

    /**
     * 字段值—>查询字段
     */
    private static void setForFields(List<FieldMapping> forFieldList, List<String> queryFieldList) {
        if (forFieldList != null) {
            List<String> fieldNameList = forFieldList.stream().map(FieldMapping::getSourceField).collect(Collectors.toList());
            queryFieldList.addAll(fieldNameList);
        }
    }

    /**
     * 给数据集加上源数据
     *
     * @param entityMap
     * @param updateDataCache
     */
    public static void addSourceData(Map<String, Object> entityMap, Map<String, Object> updateDataCache) {
        String sourceKey = "%s.%s";
        Map<String, Object> sourceMap = new HashMap<>();
        entityMap.keySet().forEach(key -> {
            if (updateDataCache != null && updateDataCache.containsKey(key)) {
                sourceMap.put(String.format(sourceKey, SOURCE_RECORD, key), updateDataCache.get(key));
            } else {
                sourceMap.put(String.format(sourceKey, SOURCE_RECORD, key), entityMap.get(key));
            }
        });
        entityMap.putAll(sourceMap);

    }
}
