package cn.granitech.util;

import cn.granitech.business.service.*;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.variantorm.pojo.TagModel;
import cn.granitech.web.pojo.FormLayout;
import cn.granitech.web.pojo.KeyValueEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 复制实体工具类
 * @Author KanXiangGui
 * @Date 2023/12/19
 * @Description
 */
public class CopyEntityHelper {

    private static final EntityManagerService entityManagerService = SpringHelper.getBean(EntityManagerService.class);

    private static final FormLayoutManager formLayoutManager = SpringHelper.getBean(FormLayoutManager.class);

    private static final LayoutService layoutService = SpringHelper.getBean(LayoutService.class);

    private static final OptionManagerService optionManagerService = SpringHelper.getBean(OptionManagerService.class);

    private static final TagManagerService tagManagerService = SpringHelper.getBean(TagManagerService.class);

    /**
     * 表单设计
     */
    public static final int FORM_DESIGN = 1;
    /**
     * 列表设计
     */
    public static final int LIST_DESIGN = 2;
    /**
     * 审批流程
     */
    public static final int APPROVAL_PROCESS = 4;


    /**
     * 复制实体
     *
     * @param sourceEntity
     * @param oldEntity
     * @param mainEntityName
     */
    public static void copyEntityData(Entity sourceEntity, Entity oldEntity, String mainEntityName) {
        sourceEntity.setPhysicalName(null);
        sourceEntity.setEntityCode(null);
        sourceEntity.setEntityId(null);
        sourceEntity.setLayoutable(oldEntity.isLayoutable());
        sourceEntity.setAuthorizable(oldEntity.isAuthorizable());
        sourceEntity.setListable(oldEntity.isListable());
        entityManagerService.createEntity(sourceEntity, mainEntityName);
    }

    /**
     * 复制字段
     *
     * @param oldEntity
     * @param newEntity
     */
    public static void copyPlainFields(Entity oldEntity, Entity newEntity) {
        for (Field oldField : oldEntity.getFieldSet()) {
            Field field = ObjectHelper.clone(oldField);
            if (!MetadataHelper.isIgnoreField(field) && !field.isMainDetailFieldFlag()) {
                field.setPhysicalName("c_" + field.getName());
                field.setOwner(newEntity);
                if (field.getType().equals(FieldTypes.OPTION)) {
                    List<OptionModel> oldOptionList = optionManagerService.getOptionList(oldEntity.getName(), field.getName());
                    List<KeyValueEntry<String, Integer>> optionList = new ArrayList<>();
                    for (OptionModel optionModel : oldOptionList) {
                        optionList.add(new KeyValueEntry(optionModel.getLabel(), optionModel.getValue()));
                    }
                    entityManagerService.createOptionField(newEntity.getEntityCode(), field, optionList);
                } else if (field.getType().equals(FieldTypes.TAG)) {
                    List<TagModel> oldTagList = tagManagerService.getTagList(oldEntity.getName(), field.getName());
                    List<String> values = oldTagList.stream().map(TagModel::getValue).collect(Collectors.toList());
                    entityManagerService.createTagField(newEntity.getEntityCode(), field, values);
                }else{
                    entityManagerService.createPlainField(newEntity.getEntityCode(), field);
                }
            }
        }
    }

    /**
     * 复制表单
     *
     * @param oldEntity
     * @param newEntity
     */
    public static void handleFormDesign(Entity oldEntity, Entity newEntity) {
        FormLayout layout = formLayoutManager.getLayout(oldEntity.getName(),null,false);
        if(layout == null){
            return;
        }
        formLayoutManager.saveLayout(newEntity.getName(),layout.getLayoutName(),layout.getShareTo(), layout.getLayoutJson());
    }

    /**
     * 复制列表
     *
     * @param oldEntity
     * @param newEntity
     */
    public static void handleListDesign(Entity oldEntity, Entity newEntity) {
        EntityRecord layoutEntityRecord = layoutService.getLayoutEntityRecord(oldEntity.getName(), "LIST", "ALL");
        if (layoutEntityRecord != null) {
            layoutEntityRecord.setFieldValue(layoutEntityRecord.getEntity().getIdField().getName(), null);
            layoutEntityRecord.setFieldValue("entityCode", newEntity.getEntityCode());
            layoutEntityRecord.setFieldValue("appAbbr", newEntity.getAppAbbr());
            layoutService.createRecord(layoutEntityRecord);
        }
    }

    /**
     * 复制审核流程
     *
     * @param oldEntity
     * @param newEntity
     */
    public static void handleApprovalProcess(Entity oldEntity, Entity newEntity) {
        if (MetadataHelper.hasApprovalField(oldEntity)) {
            entityManagerService.createApprovalSystemFields(newEntity.getEntityCode());
        }

        String configFilter = String.format(" entityCode = '%s'  AND  approvalFlowId is not null ", oldEntity.getEntityCode());
        List<EntityRecord> configList = entityManagerService.queryListRecord(SystemEntities.ApprovalConfig, configFilter, null, null, null);

        for (EntityRecord configRecord : configList) {
            ID approvalConfigId = configRecord.id();
            String flowFilter = String.format(" approvalConfigId = '%s' ", approvalConfigId);
            EntityRecord flowRecord = entityManagerService.queryOneRecord(SystemEntities.ApprovalFlow, flowFilter, null, " [createdOn] DESC ");

            configRecord.setFieldValue(configRecord.getEntity().getIdField().getName(), null);
            configRecord.setFieldValue("entityCode", newEntity.getEntityCode());
            configRecord.setFieldValue("appAbbr", newEntity.getAppAbbr());
            ID newConfigId = entityManagerService.createRecord(configRecord);

            flowRecord.setFieldValue(flowRecord.getEntity().getIdField().getName(), null);
            flowRecord.setFieldValue("approvalConfigId", newConfigId);
            entityManagerService.createRecord(flowRecord);
        }
    }
}
