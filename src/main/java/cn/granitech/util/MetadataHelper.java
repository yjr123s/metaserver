package cn.granitech.util;

import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.QuerySchema;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 实体元数据 工具类
 *
 * @Author KanXiangGui
 * @Date 2023/8/28
 * @Description
 */
public class MetadataHelper {

    private static final String FIELD_SP = ",";

    private static final String REFERENCE_SP = "\\.";



    /**
     *  实体字段过滤，过滤掉已删除的字段
     * @param entity 实体
     * @param fields 字段集合 "," 分割
     * @return 过滤后的字段集合
     */
    public static String entityFieldFilter(Entity entity,String fields) {
        if(StringUtils.isBlank(fields)){
            return fields;
        }
        Set<String> fieldList = new HashSet<>();
        Arrays.asList(fields.split(FIELD_SP)).forEach(field -> {
            field = field.trim();
            if(!field.contains(".")){
                if("*".equals(field)){
                    fieldList.addAll(entity.getFieldNames());
                }else if(entity.containsField(field)){
                    fieldList.add(field);
                }
            }else{
                String[] array = field.split(REFERENCE_SP);
                Entity referTo = entity;
                for (int i = 0; i < array.length - 1; i++) {
                    if(!referTo.containsField(array[i])){
                        return;
                    }
                    referTo = referTo.getField(array[i]).getReferTo().iterator().next();
                }
                if("*".equals(array[array.length-1])){
                    String fieldPath = field.substring(0,field.lastIndexOf("."));
                    fieldList.addAll(referTo.getFieldNames().stream().map(name -> fieldPath + "." + name).collect(Collectors.toList()));
                }else if(referTo.containsField(array[array.length-1])){
                    fieldList.add(field);
                }
            }
        });
        return String.join(FIELD_SP,fieldList);
    }


    /**
     * 判断是否存在主键ID字段
     *
     * @param querySchema
     * @param idField
     * @return
     */
    public static Boolean containsIdField(QuerySchema querySchema, Field idField) {
        String[] fieldArray = querySchema.getSelectFields().replaceAll(" ", "").split(FIELD_SP);
        for (String fldExp : fieldArray) {
            if (fldExp.equals(idField.getName())) {
                return true;
            }
        }
        return false;
    }


    /**
     * 填充鉴权相关字段
     *
     * @param fieldNames
     */
    public static String[] addOwnerFields(Entity entity,String[] fieldNames) {
        Set<String> fieldSet = new HashSet<>(Arrays.asList(fieldNames));
        //基础鉴权字段： 负责人负责部门
        if(entity.containsField(CommonFields.ownerUser)){
            fieldSet.add(CommonFields.ownerUser);
        }
        if(entity.containsField(CommonFields.ownerDepartment)){
            fieldSet.add(CommonFields.ownerDepartment);
        }
        //检查分享权限所需：id字段
        fieldSet.add(entity.getIdField().getName());

        //明细字段根据主实体数据权限鉴权，需要查询出主实体的ID
        if(entity.isDetailEntityFlag()){
            fieldSet.add(entity.getMainDetailField().getName());
        }
        //审核时固定包含查看权限，查询出审核状态
        if(entity.containsField(CommonFields.approvalStatus)){
            fieldSet.add(CommonFields.approvalStatus);
        }
        return fieldSet.toArray(new String[0]);
    }

    /**
     * 获取字段，如果字段不存在返回null
     *
     * @param entityRecord 记录
     * @param fieldName    字段名
     * @return
     */
    public static <T> T getFieldValue(EntityRecord entityRecord, String fieldName) {
        if (!entityRecord.getEntity().containsField(fieldName)) {
            return null;
        }
        Object fieldValue = entityRecord.getFieldValue(fieldName);
        if (fieldValue instanceof ID) {
            fieldValue = ((ID) fieldValue).getId();
        }
        return (T) fieldValue;
    }

    /**
     * <tt>reference</tt>  <tt>source</tt>
     *
     * @param sourceEntity
     * @param referenceEntity
     * @param includeN2N      包括多引用
     * @return
     */
    public static Field[] getReferenceToFields(Entity sourceEntity, Entity referenceEntity, boolean includeN2N) {
        List<Field> fields = new ArrayList<>();
        for (Field field : referenceEntity.getFieldSet()) {
            boolean isRef = field.getType() == FieldTypes.REFERENCE
                    || (includeN2N && field.getType() == FieldTypes.REFERENCELIST);
            if (isRef && field.getOwner().equals(sourceEntity)) {
                fields.add(field);
            }
        }
        return fields.toArray(new Field[0]);
    }

    /**
     * 忽略字段
     *
     * @param field
     * @return
     */
    public static boolean isIgnoreField(Field field) {
        String fieldName = field.getName();
        return CommonFields.createdOn.equalsIgnoreCase(fieldName)
                || CommonFields.createdBy.equalsIgnoreCase(fieldName)
                || CommonFields.modifiedOn.equalsIgnoreCase(fieldName)
                || CommonFields.modifiedBy.equalsIgnoreCase(fieldName)
                || CommonFields.ownerDepartment.equalsIgnoreCase(fieldName)
                || CommonFields.ownerUser.equalsIgnoreCase(fieldName)
                || FieldTypes.PRIMARYKEY == field.getType()
                || isApprovalField(fieldName);
    }

    /**
     * 通过名称忽略字段
     *
     * @return
     */
    public static boolean isIgnoreFieldByName(String fieldName) {
        return CommonFields.createdOn.equalsIgnoreCase(fieldName)
                || CommonFields.createdBy.equalsIgnoreCase(fieldName)
                || CommonFields.modifiedOn.equalsIgnoreCase(fieldName)
                || CommonFields.modifiedBy.equalsIgnoreCase(fieldName)
                || isApprovalField(fieldName);
    }

    /**
     * 是否审批流程字段
     *
     * @param fieldName 字段名称
     * @return
     */
    public static boolean isApprovalField(String fieldName) {
        return CommonFields.approvalStatus.equalsIgnoreCase(fieldName)
                || CommonFields.lastApprovalRemark.equalsIgnoreCase(fieldName)
                || CommonFields.lastApprovedOn.equalsIgnoreCase(fieldName)
                || CommonFields.approvalConfigId.equalsIgnoreCase(fieldName)
                || CommonFields.lastApprovedBy.equalsIgnoreCase(fieldName);
    }


    /**
     * 实体启用了具备审批流程
     *
     * @param entity
     * @return
     */
    public static boolean hasApprovalField(Entity entity) {
        return entity.containsField(CommonFields.approvalStatus) && entity.containsField(CommonFields.approvalConfigId);

    }

}
