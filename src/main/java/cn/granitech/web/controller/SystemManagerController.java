package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.autoconfig.DatabaseConfig;
import cn.granitech.autoconfig.JsonMessageSource;
import cn.granitech.business.service.EntityManagerService;
import cn.granitech.business.service.OptionManagerService;
import cn.granitech.business.service.SystemConstantService;
import cn.granitech.business.service.TagManagerService;
import cn.granitech.business.service.database.DatabaseService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.ReservedFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.variantorm.util.MDHelper;
import cn.granitech.web.enumration.DatabaseTypeEnum;
import cn.granitech.web.enumration.EntityExtraAttrEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.*;
import cn.granitech.web.pojo.application.CloudStorageSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.exportData.ExportEntityData;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.qiniu.common.QiniuException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/9/3 15:44
 * @Version: 1.0
 */

@RestController
@RequestMapping("/systemManager")
public class SystemManagerController extends BaseController {

    @Autowired
    EntityManagerService entityManagerService;

    @Autowired
    OptionManagerService optionManagerService;

    @Autowired
    TagManagerService tagManagerService;

    @Autowired
    DatabaseService databaseService;
    @Resource
    DatabaseConfig databaseConfig;
    @Resource
    PersistenceManager pm;
    @Resource
    SystemSetting systemSetting;
    @Resource
    SystemConstantService systemConstantService;

    //筛选功能需要屏蔽的字段
    private final static List<String> SHIELD_FIELD_OF_FILTER = Arrays.asList(new String[]{"User.loginPwd", "User.dingTalkUserId"
            ,"Department.dingDepartmentId","ApprovalConfig.entityCode","ApprovalConfig.runningTotal","ApprovalConfig.completeTotal"});

    /**
     * 查询实体列表
     *
     * @param queryInternal 是否查询内部实体
     * @param appAbbr       查询指定应用实体(为空查询所有实体,为 NOT_APP 查询非应用实体,其他 查询对应的应用实体)
     * @return
     */
    @RequestMapping("/getEntitySet")
    public ResponseBean<List<Map<String, Object>>> getEntitySet(@RequestParam(defaultValue = "false")boolean queryInternal
                ,String appAbbr) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        Collection<Entity> entitySet = EntityHelper.getEntitySet(appAbbr);
        entitySet.forEach(entity -> {
            if (!queryInternal && SystemEntities.isInternalEntity(entity.getName()))
                return;  //跳出当前循环，进入下一次循环
            Map<String, Object> entityMap = new LinkedHashMap<>();
            entityMap.put("name", entity.getName());
            entityMap.put("label", entity.getLabel());
            entityMap.put("entityCode", entity.getEntityCode());
            entityMap.put("systemEntityFlag", SystemEntities.isSystemEntity(entity.getName()));
            entityMap.put("detailEntityFlag", entity.isDetailEntityFlag());
            if(entity.isDetailEntityFlag()){
                entityMap.put("mainEntityCode", entity.getMainEntity().getEntityCode());
                entityMap.put("mainEntityName", entity.getMainEntity().getName());
            }
            entityMap.put("layoutable", layoutEnabled(entity));
            entityMap.put("listable", entity.isListable());
            entityMap.put("appAbbr", entity.getAppAbbr());
            entityMap.put("isInstalled", entity.isInstalled());
            entityMap.put("idFieldName", entity.getIdField().getName());
            entityMap.put("nameFieldName", (entity.getNameField()==null?entity.getIdField():entity.getNameField()).getName());
            entityMap.put("internalEntityFlag", SystemEntities.isInternalEntity(entity.getName()));
            entityMap.put("tags", entity.getTags());
            resultList.add(entityMap);
        });
        return ResponseHelper.ok(resultList, "success");
    }

    @RequestMapping("/filterEntitySet")
    public ResponseBean<List<Map<String, Object>>> filterEntitySet(@RequestParam("keyword") String keyword,String appAbbr) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        Collection<Entity> entitySet = EntityHelper.getEntitySet(appAbbr);
        entitySet.forEach(entity -> {
            if (SystemEntities.isInternalEntity(entity.getName())) {
                return;  //跳出当前循环，进入下一次循环
            }

            if (StringUtils.isNotBlank(keyword) && (!entity.getName().contains(keyword)) &&
                !entity.getLabel().contains(keyword) && !entity.getEntityCode().toString().contains(keyword)) {
                return;
            }

            Map<String, Object> entityMap = new LinkedHashMap<>();
            entityMap.put("name", entity.getName());
            entityMap.put("label", entity.getLabel());
            entityMap.put("entityCode", entity.getEntityCode());
            entityMap.put("systemEntityFlag", SystemEntities.isSystemEntity(entity.getName()));
            entityMap.put("detailEntityFlag", entity.isDetailEntityFlag());
            entityMap.put("layoutable", layoutEnabled(entity));
            entityMap.put("listable", entity.isListable());
            entityMap.put("idFieldName", entity.getIdField().getName());
            entityMap.put("appAbbr", entity.getAppAbbr());
            entityMap.put("internalEntityFlag", SystemEntities.isInternalEntity(entity.getName()));
            entityMap.put("tags", entity.getTags());
            resultList.add(entityMap);
        });
        return ResponseHelper.ok(resultList, "success");
    }

    /* 从实体也开放表单设计 */
    private boolean layoutEnabled(Entity entity) {
        return entity.isDetailEntityFlag() || entity.isLayoutable();
    }

    @RequestMapping("/getFieldSet")
    public ResponseBean<List<Map<String, Object>>> getFieldSet(@RequestParam("entity") String entityName) {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        List<Map<String, Object>> resultList = new ArrayList<>();
        entity.getFieldSet().forEach(field -> {
            Map<String, Object> fieldMap = new HashMap<>();
            fieldMap.put("name", field.getName());
            fieldMap.put("label", field.getLabel());
            fieldMap.put("type", field.getType().getName());
            fieldMap.put("reserved", MDHelper.isReservedField(field));
            if (field.getReferTo() != null) {
                Entity fieldEntity = field.getReferTo().iterator().next();
                fieldMap.put("referTo", fieldEntity.getName());
            }
            resultList.add(fieldMap);
        });

        return ResponseHelper.ok(resultList, "success");
    }

    @RequestMapping("/getFieldListOfEntity")
    public ResponseBean<List<Map<String, Object>>> getFieldListOfEntity(@RequestParam("entity") String entityName) {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        List<Map<String, Object>> resultList = new ArrayList<>();
        entity.getFieldSet().forEach(field -> {
            Map<String, Object> fieldMap = new HashMap<>();
            fieldMap.put("name", field.getName());
            fieldMap.put("label", field.getLabel());
            fieldMap.put("creatable", field.isCreatable());
            fieldMap.put("updatable", field.isUpdatable());
            fieldMap.put("physicalName", field.getPhysicalName());
            fieldMap.put("type", field.getType().getName());
            fieldMap.put("idFieldFlag", field.isIdFieldFlag());
            fieldMap.put("nameFieldFlag", field.isNameFieldFlag());
            fieldMap.put("mainDetailFieldFlag", field.isMainDetailFieldFlag());
            fieldMap.put("nullable", field.isNullable());
            if ((field.getReferTo() == null) || (field.getReferTo().isEmpty())) {
                fieldMap.put("referTo", null);
            } else {
                StringBuilder referTos = new StringBuilder();
                field.getReferTo().forEach(ref -> {
                    referTos.append(ref.getName()).append(",");
                });
                fieldMap.put("referTo", referTos.toString());
            }
            fieldMap.put("reserved", MDHelper.isReservedField(field));

            resultList.add(fieldMap);
        });

        return ResponseHelper.ok(resultList, "success");
    }

    /**
     * 获取主实体及明细实体（如存在）所有字段列表
     *
     * @param entityName 实体名称
     * @return 字段名-显示名键值对map的list
     */
    @RequestMapping("/getMDFieldList")
    public ResponseBean<Map<String, List<Map<String, String>>>> getMDFieldList(
            @RequestParam("entity") String entityName) throws QiniuException {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        List<Map<String, String>> fieldMapList = new ArrayList<>();
        entity.getFieldSet().forEach(field -> {
            Map<String, String> fieldMap = new HashMap<String, String>();
            fieldMap.put("name", field.getName());
            fieldMap.put("label", field.getLabel());
            fieldMap.put("type", field.getType().getName());
            fieldMap.put("required", field.isNullable() ? "0" : "1");
            addExtraPropertiesOfField(field, fieldMap);
            fieldMapList.add(fieldMap);

            //处理引用字段的表单虚拟字段
            appendVirtualFieldsOfReference(field, fieldMapList, false);
        });

        List<Map<String, String>> refFieldMapList = new ArrayList<>();
        //处理明细实体字体
        if (entity.getDetailEntitySet() != null) {
            entity.getDetailEntitySet().forEach(detailEntity -> {
                detailEntity.getFieldSet().forEach(field -> {
                    Map<String, String> fieldMap = new HashMap<String, String>();
                    String detailEntityLabel = detailEntity.getLabel();
                    fieldMap.put("name", field.getName());
                    fieldMap.put("label", detailEntityLabel + "." + field.getLabel());
                    fieldMap.put("type", field.getType().getName());
                    fieldMap.put("required", field.isNullable() ? "0" : "1");
                    addExtraPropertiesOfField(field, fieldMap);
                    fieldMap.put("detailEntity", detailEntity.getName());
                    fieldMapList.add(fieldMap);

                    //处理引用字段的表单虚拟字段
                    appendVirtualFieldsOfReference(field, fieldMapList, true);
                });
            });
        }

        //处理明细实体列表
        List<Map<String, String>> sfMapList = new ArrayList<>();
        if (entity.getDetailEntitySet() != null) {
            entity.getDetailEntitySet().forEach(detailEntity -> {
                Map<String, String> entityMap = new HashMap<String, String>();
                entityMap.put("name", detailEntity.getName());
                entityMap.put("label", detailEntity.getLabel());
                sfMapList.add(entityMap);
            });
        }
        //处理引用实体列表
        List<Map<String, String>> rfMapList = EntityHelper.getReferenceEntityList(
                entityManagerService.getMetadataManager(), entityName, true);

        Map<String, List<Map<String, String>>> resultMap = new HashMap<String, List<Map<String, String>>>();
        resultMap.put("fieldList", fieldMapList);
        resultMap.put("subFormList", sfMapList);
        resultMap.put("referenceFormList", rfMapList);
        resultMap.put("storageSetting", getStorageSetting());

        return ResponseHelper.ok(resultMap, "success");
    }

    private void appendVirtualFieldsOfReference(Field field, List<Map<String, String>> fieldMapList,
                                                Boolean detailEntityFlag) {
        if (field.getType().equals(FieldTypes.REFERENCE) && !field.isMainDetailFieldFlag() && 
                !field.getReferTo().isEmpty()) {
            Entity refEntity = field.getReferTo().iterator().next();
            if ((field.getReferenceSetting() != null) && !field.getReferenceSetting().isEmpty()) {
                ReferenceModel refModel = field.getReferenceSetting().get(0);
                if (refModel.getVirtualFields() != null) {
                    refModel.getVirtualFields().forEach(virtualFieldName -> {
                        Field virtualField = EntityHelper.getEntityField(refEntity, virtualFieldName);
                        Map<String, String> virtualFieldMap = new HashMap<String, String>();
                        virtualFieldMap.put("name", field.getName() + "##" + virtualFieldName);
                        virtualFieldMap.put("label", field.getLabel() + "." + virtualField.getLabel());
                        virtualFieldMap.put("type", virtualField.getType().getName());
                        virtualFieldMap.put("required", virtualField.isNullable() ? "0" : "1");
                        virtualFieldMap.put("virtualFlag", "1");
                        if (detailEntityFlag) {
                            virtualFieldMap.put("detailEntity", field.getOwner().getName());
                        }
                        addExtraPropertiesOfField(virtualField, virtualFieldMap);
                        fieldMapList.add(virtualFieldMap);
                    });
                }
            }
        }
    }

    private void appendFieldListOfRefEntity(Entity entity, List<Map<String, String>> refFieldMapList, 
                                            Boolean detailEntityFlag) {
        entity.getFieldSet().stream().filter(field -> FieldTypes.REFERENCE == field.getType() && 
                        !field.getReferTo().isEmpty() && !field.isMainDetailFieldFlag())
                .sorted(Comparator.comparing(field -> ReservedFields.isReservedField(entity.getName(), field.getName())
                )).forEach(refField -> {
                    if (CommonFields.containField(refField.getName())) {  //跳过创建用户、修改用户、所属部门、所属用户系统字段
                        return;
                    }
                    
                    Entity refEntity = refField.getReferTo().iterator().next();
                    if (refField.getReferenceSetting() != null && !refField.getReferenceSetting().isEmpty()) {
                        ReferenceModel refModel = refField.getReferenceSetting().get(0);
                        if (refModel.getVirtualFields() != null) {
                            refModel.getVirtualFields().forEach(virtualField -> {
                                Field field = refEntity.getField(virtualField);
                                Map<String, String> fieldMap = new HashMap<>();
                                fieldMap.put("name", refField.getName() + "##" + field.getName());
                                fieldMap.put("label", refField.getLabel() + "." + field.getLabel());
                                fieldMap.put("type", field.getType().getName());
                                fieldMap.put("required", field.isNullable() ? "0" : "1");
                                fieldMap.put("virtualFlag", "1");  //设置虚拟字段标志
                                if (detailEntityFlag) {
                                    fieldMap.put("detailEntity", entity.getName());
                                }
                                addExtraPropertiesOfField(field, fieldMap);
                                refFieldMapList.add(fieldMap);
                            });
                        }
                    }
                });
    }

    private static void addExtraPropertiesOfField(Field field, Map<String, String> fieldMap) {
        FieldViewModel fieldViewModel = field.getFieldViewModel();

        if (field.getType().equals(FieldTypes.TEXT) || field.getType().equals(FieldTypes.TEXTAREA)) {
            if (fieldViewModel != null) {
                fieldMap.put("minLength", fieldViewModel.getMinLength() == null ? null : fieldViewModel.getMinLength().toString());
                fieldMap.put("maxLength", fieldViewModel.getMaxLength() == null ? null : fieldViewModel.getMaxLength().toString());
            }
            
            if (field.getType().equals(FieldTypes.TEXTAREA) && (fieldViewModel != null)) {
                fieldMap.put("rows", fieldViewModel.getRows() == null ? null : fieldViewModel.getRows().toString());
            }
        }

        if (field.getType().equals(FieldTypes.DECIMAL) || field.getType().equals(FieldTypes.INTEGER) ||
            field.getType().equals(FieldTypes.PERCENT) || field.getType().equals(FieldTypes.MONEY)) {
            if (fieldViewModel != null) {
                fieldMap.put("precision", fieldViewModel.getPrecision() == null ? "2" : fieldViewModel.getPrecision().toString());
                if  (field.getType().equals(FieldTypes.INTEGER)) {
                    fieldMap.put("precision", "0");
                }
                fieldMap.put("min", fieldViewModel.getMinValue() == null ? null : fieldViewModel.getMinValue().toString());
                fieldMap.put("max", fieldViewModel.getMaxValue() == null ? null : fieldViewModel.getMaxValue().toString());
            }
        }

        if (field.getType().equals(FieldTypes.PICTURE) || field.getType().equals(FieldTypes.FILE)) {
            if (fieldViewModel != null) {
                fieldMap.put("maxFileCount", fieldViewModel.getMaxFileCount() == null ? "2" : fieldViewModel.getMaxFileCount().toString());
                fieldMap.put("fileMaxSize", fieldViewModel.getFileMaxSize() == null ? null : fieldViewModel.getFileMaxSize().toString());
                fieldMap.put("uploadHint", fieldViewModel.getUploadHint() == null ? null : fieldViewModel.getUploadHint());
                fieldMap.put("uploadFileTypes", fieldViewModel.getUploadFileTypes() == null ? null : 
                        String.join(",", fieldViewModel.getUploadFileTypes()));
            }
        }
        
        if (field.getType().equals(FieldTypes.AREASELECT)) {
            if (fieldViewModel != null) {
                fieldMap.put("areaDataType", fieldViewModel.getAreaDataType() == null ? null : fieldViewModel.getAreaDataType().toString());
            }
        }

        if (field.getType().equals(FieldTypes.REFERENCE)) {
            if (fieldViewModel != null) {
                fieldMap.put("searchDialogWidth", fieldViewModel.getSearchDialogWidth() == null ? "520px"
                        : fieldViewModel.getSearchDialogWidth().toString() + "px");
            } else {
                fieldMap.put("searchDialogWidth", "520px");
            }

            //判断是否引用用户或部门
            if (EntityHelper.isReferTo(field, SystemEntities.User)) {
                fieldMap.put("refUserFlag", "1");
            } else if (EntityHelper.isReferTo(field, SystemEntities.Department)) {
                fieldMap.put("refDepartmentFlag", "1");
            }
        }
    }

    public List<Map<String, String>> getStorageSetting() throws QiniuException {
        List<Map<String, String>> resultList = new ArrayList<Map<String, String>>();
        Map<String, String> paramMap = new HashMap<>();
        CloudStorageSetting cloudStorageSetting = systemSetting.getCloudStorageSetting();

        boolean cloudStorage = ObjectUtil.isNotNull(cloudStorageSetting) && cloudStorageSetting.isOpenStatus()
                && StringUtils.isNotBlank(cloudStorageSetting.getHost()) && StringUtils.isNotBlank(cloudStorageSetting.getBucket())
                && StringUtils.isNotBlank(cloudStorageSetting.getSecretKey()) && StringUtils.isNotBlank(cloudStorageSetting.getAccessKey());
        paramMap.put("cloudStorage", cloudStorage ? "true" : "false");
        if (cloudStorage) {
            paramMap.put("cloudStorageType", FileUploadController.QINIU_STORAGE);
        }
        System.err.println(paramMap);
        resultList.add(paramMap);

        return resultList;
    }

    /**
     * 获取明细实体列表
     *
     * @param entityName 实体名称
     * @return 实体名-显示名键值对map的list
     */
    @RequestMapping("/getDetailEntityList")
    public ResponseBean<List<Map<String, String>>> getDetailEntityList(@RequestParam("entity") String entityName) {
        List<Map<String, String>> resultList = new ArrayList<>();
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        if (entity.getDetailEntitySet() != null) {
            entity.getDetailEntitySet().forEach(detailEntity -> {
                Map<String, String> entityMap = new HashMap<String, String>();
                entityMap.put("name", detailEntity.getName());
                entityMap.put("label", detailEntity.getLabel());
                resultList.add(entityMap);
            });
        }

        return ResponseHelper.ok(resultList, "success");
    }


    @RequestMapping("/getFieldListByRefField")
    public ResponseBean<List<Map<String, Object>>> getFieldListByRefField(@RequestParam(value = "entity") String entityName
            ,@RequestParam(value = "refField") String refField
            ,@RequestParam(defaultValue = "true")boolean queryReference) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field field = entity.getField(refField);
        return getFieldListOfAssociated(field.getReferTo().iterator().next().getName(),queryReference);
    }

    /**
     * 查询实体可用于筛选的字段
     *
     * @param entityName (entityName,entityCode)二选一
     * @param queryReference  是否查询主引用字段
     *
     * @return
     */
    @RequestMapping("/getFieldListOfFilter")
    public ResponseBean<List<Map<String, Object>>> getFieldListOfAssociated(@RequestParam(value = "entity") String entityName
            ,@RequestParam(defaultValue = "true")boolean queryReference) {
        MetadataManager md = entityManagerService.getMetadataManager();
        Entity entity = entityName.matches(RegexHelper.NUMBER)?md.getEntity(new Integer(entityName)):md.getEntity(entityName);
        List<Map<String, Object>> resultList = new ArrayList<>();

        List<Field> resultFields = new ArrayList<>();


        List<Field> associatedFields = new ArrayList<>();
        //统计引用字段
        entity.getSortedFieldSet().forEach(field -> {
            resultFields.add(field);
            if (field.getType().getName().equals(FieldTypes.REFERENCE_TYPE_NAME) && queryReference) {
                associatedFields.add(field);
            }
        });

        //查询引用实体字段
        associatedFields.forEach(assField -> {
            Entity assEntity = assField.getReferTo().iterator().next();
            assEntity.getFieldSet().forEach(field -> {
//                if (field.getType().getName().equals(FieldTypes.REFERENCE_TYPE_NAME)) {
//                    Entity fieldEntity = field.getReferTo().iterator().next();
//                    if (!fieldEntity.getName().equals("User")
//                            && !fieldEntity.getName().equals("Department")) {
//                        return;
//                    }
//                }
                if(SHIELD_FIELD_OF_FILTER.contains(assEntity.getName()+"."+field.getName())){
                    return;
                }
                field = ObjectHelper.clone(field);
                field.setName(assField.getName() + "." + field.getName());
                field.setLabel(assField.getLabel() + "." + field.getLabel());
                resultFields.add(field);
            });
        });


        resultFields.forEach(field -> {
            String fieldType = field.getType().getName();
            if (fieldType.equals(FieldTypes.PRIMARY_KEY_TYPE_NAME)
                    || fieldType.equals(FieldTypes.FILE_TYPE_NAME)
                    || fieldType.equals(FieldTypes.PICTURE_TYPE_NAME)
                    || fieldType.equals(FieldTypes.ANY_REFERENCE_TYPE_NAME)) {
                return;
            }
            Map<String, Object> fieldMap = new HashMap<>();
            fieldMap.put("name", field.getName());
            fieldMap.put("label", field.getLabel());
            fieldMap.put("type", field.getType().getName());
            if (field.getReferTo() != null) {
                Entity fieldEntity = field.getReferTo().iterator().next();
                fieldMap.put("referTo", fieldEntity.getName());
            }
            //字段多状态数据
            entityManagerService.putFieldOptionData(field,fieldMap);
            resultList.add(fieldMap);
        });

        return ResponseHelper.ok(resultList, "success");
    }


    @RequestMapping("/getEntityProps")
    public ResponseBean<Map<String, Object>> getEntityProps(@RequestParam("entity") String entityName) {
        Map<String, Object> resultMap = new HashMap<>();
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        resultMap.put("name", entity.getName());
        resultMap.put("label", entity.getLabel());
        resultMap.put("entityCode", entity.getEntityCode());
        resultMap.put("physicalName", entity.getPhysicalName());
        if (entity.getNameField() == null) {
            resultMap.put("nameField", null);
        } else {
            resultMap.put("nameField", entity.getNameField().getLabel());
        }
        resultMap.put("detailEntityFlag", entity.isDetailEntityFlag());
        resultMap.put("mainEntity", entity.getMainEntity());
        resultMap.put("layoutable", layoutEnabled(entity));
        resultMap.put("listable", entity.isListable());
        resultMap.put("authorizable", entity.isAuthorizable());
        resultMap.put("assignable", entity.isAssignable());
        resultMap.put("shareable", entity.isShareable());
        resultMap.put("tags", entity.getTags());

        //设置排序字段
        String attribute = EntityExtraAttrEnum.DISPLAY_ORDER_FIELD.getAttribute(entity);
        if(attribute != null && entity.containsField(attribute)){
            resultMap.put("displayOrderField",attribute);
            resultMap.put("displayOrderFieldLabel",entity.getField(attribute).getLabel());
            //排序自动编号
            Boolean autoDisplayOrder = EntityExtraAttrEnum.AUTO_DISPLAY_ORDER.getBooleanAttribute(entity, true);
            resultMap.put("detailEntityAutoDisplayOrder",autoDisplayOrder);
            //排序规则
            Boolean detailEntityDisplayOrderIsAsc = EntityExtraAttrEnum.DISPLAY_ORDER_IS_ASC.getBooleanAttribute(entity,true);
            resultMap.put("detailEntityDisplayOrderIsAsc",detailEntityDisplayOrderIsAsc);
        }

        return ResponseHelper.ok(resultMap, "success");
    }

    @RequestMapping("/getAllTagsOfEntity")
    public ResponseBean<List<String>> getAllTagsOfEntity(String appAbbr) {
        List<String> tagsList = entityManagerService.getAllTagsOfEntity(appAbbr);

        return ResponseHelper.ok(tagsList, "success");
    }

    @RequestMapping("/createEntity")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Entity> createEntity(@RequestBody Entity entity,
                                             @RequestParam("mainEntity") String mainEntityName) {
        if (StringUtils.isBlank(entity.getName()) || StringUtils.isBlank(entity.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }

        if (MysqlKeywordHelper.containsKeyword(entity.getName())) {
            throw new ServiceException("实体名称不能使用数据库关键字！");
        }

        entityManagerService.createEntity(entity, mainEntityName);
        return ResponseHelper.ok(entity, "success");
    }

    @RequestMapping("/updateEntityLabel")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Boolean> updateEntityLabel(@RequestParam("entity") String entityName,
                                                   @RequestParam("entityLabel") String entityLabel) {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        if (!entity.getLabel().equals(entityLabel.trim())) {
            entity.setLabel(entityLabel.trim());
            entityManagerService.updateEntity(entity);
        }

        return ResponseHelper.ok(Boolean.TRUE, "success");
    }

    @RequestMapping("/updateEntityTags")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Boolean> updateEntityTags(@RequestParam("entity") String entityName,
                                                   @RequestParam("tags") String tags) {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        if (StringUtils.isNotBlank(tags)) {
            entity.setTags(tags);
        } else {
            entity.setTags(null);
        }
        entityManagerService.updateEntity(entity);

        return ResponseHelper.ok(Boolean.TRUE, "success");
    }

    @RequestMapping("/entityCanBeDeleted")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Boolean> entityCanBeDeleted(@RequestParam("entity") String entityName) {
        Boolean checkResult = entityManagerService.entityCanBeDeleted(entityName);
        return ResponseHelper.ok(checkResult, "success");
    }

    @RequestMapping("/deleteEntity")
    @SystemRight(SystemRightEnum.ENTITY_DELETE)
    public ResponseBean<Boolean> deleteEntity(@RequestParam("entity") String entityName) throws JsonProcessingException {
        boolean found = entityManagerService.getMetadataManager().containsEntity(entityName);
        if (!found) {
            throw new IllegalArgumentException("实体" + entityName + "不存在!");
        }

        entityManagerService.deleteEntity(entityName);
        return ResponseHelper.ok(Boolean.TRUE, "success");
    }

    @RequestMapping("/getTextFieldListOfEntity")
    public ResponseBean<List<Map<String, Object>>> getEntityTextFieldList(@RequestParam("entity") String entityName) {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        List<Map<String, Object>> resultList = new ArrayList<>();
        entity.getFieldSet().forEach(field -> {
            if ((field.getType() == FieldTypes.TEXT) || (field.getType() == FieldTypes.TEXTAREA)) {
                Map<String, Object> fieldMap = new HashMap<>();
                fieldMap.put("name", field.getName());
                fieldMap.put("label", field.getLabel());
                fieldMap.put("nameFieldFlag", field.isNameFieldFlag());
                resultList.add(fieldMap);
            }
        });

        return ResponseHelper.ok(resultList, "success");
    }

    /**
     * 设置名称字段
     * @param entityName
     * @param nameFieldName
     * @return
     */
    @RequestMapping("/updateEntityNameField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Boolean> updateEntityNameField(@RequestParam("entity") String entityName,
                                                       @RequestParam("nameField") String nameFieldName) {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        Field newNameField = entity.getField(nameFieldName);
        entityManagerService.updateEntityNameField(entity, newNameField);

        return ResponseHelper.ok(Boolean.TRUE, "success");
    }

    /**
     * 设置排序字段
     * @param entityName
     * @param fieldName
     * @return
     */
    @RequestMapping("/updateDisplayOrderField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Boolean> updateDisplayOrderField(String entityName,String fieldName,boolean autoDisplayOrder,boolean displayOrderIsAsc) {
        entityManagerService.updateDisplayOrderField(entityName, fieldName,autoDisplayOrder,displayOrderIsAsc);
        return ResponseHelper.ok(Boolean.TRUE, "success");
    }


    @RequestMapping("/addField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> addPlainField(@RequestBody Field field, @RequestParam("entity") String entityName) {
        if (StringUtils.isBlank(field.getName()) || StringUtils.isBlank(field.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }
        field.setPhysicalName("c_" + field.getName());
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        field.setOwner(entity);
        entityManagerService.createPlainField(entity.getEntityCode(), field);

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/updateField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> updatePlainField(@RequestBody Field field, @RequestParam("entity") String entityName) {
        if (StringUtils.isBlank(field.getName()) || StringUtils.isBlank(field.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }

        if (entityManagerService.isReservedField(field.getName(), entityName)) {
            throw new IllegalArgumentException("系统字段不可修改!");
        }

        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        entityManagerService.updatePlainField(entity.getEntityCode(), field);

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/addOptionField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> addOptionField(@RequestBody OptionRequestBody requestBody, @RequestParam("entity") String entityName) {
        Field field = requestBody.getField();
        if (StringUtils.isBlank(field.getName()) || StringUtils.isBlank(field.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }
        field.setPhysicalName("c_" + field.getName());
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        field.setOwner(entity);
        entityManagerService.createOptionField(entity.getEntityCode(), field, requestBody.getOptionList());

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/updateOptionField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> updateOptionField(@RequestBody OptionRequestBody requestBody, @RequestParam("entity") String entityName) {
        Field field = requestBody.getField();
        if (StringUtils.isBlank(field.getName()) || StringUtils.isBlank(field.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        field.setOwner(entity);
        entityManagerService.updateOptionField(entity.getEntityCode(), field, requestBody.getOptionList());

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/addTagField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> addTagField(@RequestBody TagRequestBody requestBody, @RequestParam("entity") String entityName) {
        Field field = requestBody.getField();
        if (StringUtils.isBlank(field.getName()) || StringUtils.isBlank(field.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }
        field.setPhysicalName("c_" + field.getName());
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        field.setOwner(entity);
        entityManagerService.createTagField(entity.getEntityCode(), field, requestBody.getTagList());

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/updateTagField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> updateTagField(@RequestBody TagRequestBody requestBody, @RequestParam("entity") String entityName) {
        Field field = requestBody.getField();
        if (StringUtils.isBlank(field.getName()) || StringUtils.isBlank(field.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        field.setOwner(entity);
        entityManagerService.updateTagField(entity.getEntityCode(), field, requestBody.getTagList());

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/addRefField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> addReferenceField(@RequestBody Field field, @RequestParam("entity") String entityName,
                                                 @RequestParam("refEntity") String refEntityName) {
        if (StringUtils.isBlank(field.getName()) || StringUtils.isBlank(field.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }

        field.setPhysicalName("c_" + field.getName());
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        Entity refEntity = entityManagerService.getMetadataManager().getEntity(refEntityName);
        Set<Entity> referTo = new LinkedHashSet<Entity>() {{
            add(refEntity);
        }};
        field.setReferTo(referTo);
        field.setOwner(entity);
        entityManagerService.createPlainField(entity.getEntityCode(), field);

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/updateRefField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> updateReferenceField(@RequestBody Field field, @RequestParam("entity") String entityName,
                                                    @RequestParam("refEntity") String refEntityName) {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        entityManagerService.updatePlainField(entity.getEntityCode(), field);

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/addAnyRefField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> addAnyReferenceField(@RequestBody Field field, @RequestParam("entity") String entityName,
                                                    @RequestParam("referTo") String referToEntities) {
        if (StringUtils.isBlank(field.getName()) || StringUtils.isBlank(field.getLabel())) {
            throw new IllegalArgumentException("name or label must be not null");
        }

        field.setPhysicalName("c_" + field.getName());
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        field.setOwner(entity);
        String[] referToArray = referToEntities.split(",");
        Set<Entity> referTo = new LinkedHashSet<>();
        for (String refEntityName : referToArray) {
            if (StringUtils.isNotBlank(refEntityName)) {
                Entity refEntity = entityManagerService.getMetadataManager().getEntity(refEntityName);
                referTo.add(refEntity);
            }
        }
        field.setReferTo(referTo);
        entityManagerService.createPlainField(entity.getEntityCode(), field);

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/updateAnyRefField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Field> updateAnyReferenceField(@RequestBody Field field, @RequestParam("entity") String entityName,
                                                       @RequestParam("referTo") String referToEntities) {
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        String[] referToArray = referToEntities.split(",");
        Set<Entity> referTo = new LinkedHashSet<>();
        for (String refEntityName : referToArray) {
            if (StringUtils.isNotBlank(refEntityName)) {
                Entity refEntity = entityManagerService.getMetadataManager().getEntity(refEntityName);
                referTo.add(refEntity);
            }
        }
        field.setReferTo(referTo);
        entityManagerService.updatePlainField(entity.getEntityCode(), field);

        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/fieldCanBeDeleted")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Boolean> fieldCanBeDeleted(@RequestParam("entity") String entityName,
                                                   @RequestParam("field") String fieldName) {
        Boolean checkResult = entityManagerService.fieldCanBeDeleted(entityName, fieldName);
        return ResponseHelper.ok(checkResult, "success");
    }

    @RequestMapping("/fieldCanBeEdited")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Boolean> fieldCanBeEdited(@RequestParam("entity") String entityName,
                                                  @RequestParam("field") String fieldName) {
        Boolean checkResult = entityManagerService.fieldCanBeEdited(entityName, fieldName);
        return ResponseHelper.ok(checkResult, "success");
    }

    @RequestMapping("/deleteField")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<Boolean> deleteField(@RequestParam("entity") String entityName,
                                             @RequestParam("field") String fieldName) throws IllegalAccessException {
        entityManagerService.deleteField(entityName, fieldName);
        return ResponseHelper.ok(Boolean.TRUE, "success");
    }

    /* 获取一对一引用字段附加属性 */
    @RequestMapping("/getRefFieldExtras")
    public ResponseBean<Map<String, Object>> getReferenceFieldExtras(@RequestParam("entity") String entityName,
                                                                     @RequestParam("field") String fieldName) {
        Map<String, Object> resultMap = new HashMap<>();
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        Field field = entity.getField(fieldName);
        if (!field.getType().equals(FieldTypes.REFERENCE) && !field.getType().equals(FieldTypes.REFERENCELIST)) {
            return ResponseHelper.fail(resultMap, "field type mismatch");
        }

        Entity refEntity = field.getReferTo().iterator().next();
        resultMap.put("refEntityName", refEntity.getName());
        resultMap.put("refEntityLabel", refEntity.getLabel());
        resultMap.put("refEntityFullName", refEntity.getLabel() + "(" + refEntity.getName() + ")");
        resultMap.put("currentRefEntity", refEntity.getName());
        List<ReferenceModel> refSetting = field.getReferenceSetting();
        StringBuilder refEntityAndFieldsSb = new StringBuilder().append(refEntity.getLabel()).append("[");
        List<Map<String, String>> selectedFieldItems = new ArrayList<>();
        List<Map<String, String>> virtualFields = new ArrayList<>();
        if ((refSetting == null) || (refSetting.isEmpty())) {
            Map<String, String> selectedFieldMap = new HashMap<>();
            String idFieldLabel = refEntity.getIdField().getLabel();
            refEntityAndFieldsSb.append(idFieldLabel).append(",");
            selectedFieldMap.put("name", refEntity.getIdField().getName());
            selectedFieldMap.put("label", idFieldLabel);
            selectedFieldItems.add(selectedFieldMap);

            if (refEntity.getNameField() != null) {
                String nameFieldLabel = refEntity.getNameField().getLabel();
                refEntityAndFieldsSb.append(nameFieldLabel).append(",");
                selectedFieldMap.put("name", refEntity.getNameField().getName());
                selectedFieldMap.put("label", nameFieldLabel);
                selectedFieldItems.add(selectedFieldMap);
            }
        } else {
            ReferenceModel referenceModel = field.getReferenceSetting().get(0);
            for (String fldName : referenceModel.getFieldList()) {
                if (EntityHelper.getEntityField(refEntity, fldName) == null) {
                    continue;
                }
                Map<String, String> selectedFieldMap = new HashMap<>();
                String selectedFieldLabel = EntityHelper.getEntityFieldLabel(refEntity, fldName);
                refEntityAndFieldsSb.append(selectedFieldLabel).append(",");
                selectedFieldMap.put("name", fldName);
                selectedFieldMap.put("label", selectedFieldLabel);
                selectedFieldItems.add(selectedFieldMap);
            }
            if(referenceModel.getVirtualFields() != null){
                for (String virtualField : referenceModel.getVirtualFields()) {
                    if (EntityHelper.getEntityField(refEntity, virtualField) == null) {
                        continue;
                    }
                    Map<String, String> selectedFieldMap = new HashMap<>();
                    String selectedFieldLabel = EntityHelper.getEntityFieldLabel(refEntity, virtualField);
                    selectedFieldMap.put("name", virtualField);
                    selectedFieldMap.put("label", selectedFieldLabel);
                    virtualFields.add(selectedFieldMap);
                }
            }
            resultMap.put("fieldStyleMap",referenceModel.getFieldStyleMap());

        }
        refEntityAndFieldsSb.append("]");
        resultMap.put("refEntityAndFields", refEntityAndFieldsSb.toString());
        resultMap.put("selectedFieldItems", selectedFieldItems);
        resultMap.put("virtualFields", virtualFields);

        List<Map<String, Object>> fieldMapList = new ArrayList<>();
        refEntity.getFieldSet().forEach(fieldItem -> {
            if (fieldItem.getType() != FieldTypes.PRIMARYKEY) {
                Map<String, Object> fieldMap = new HashMap<>();
                fieldMap.put("name", fieldItem.getName());
                fieldMap.put("label", fieldItem.getLabel());
                fieldMap.put("type", fieldItem.getType().getName());
                fieldMap.put("reserved", MDHelper.isReservedField(field));
                fieldMapList.add(fieldMap);
            }
        });
        resultMap.put("fieldItems", fieldMapList);

        return ResponseHelper.ok(resultMap, "success");
    }

    @RequestMapping("/getField")
    public ResponseBean<Field> getFieldObject(@RequestParam("entity") String entityName, @RequestParam("field") String fieldName) {
        Field field = entityManagerService.getMetadataManager().getEntity(entityName).getField(fieldName);
        if (field.getFieldViewModel() == null) {
            field.setFieldViewModel( new FieldViewModel() );
        }
        return ResponseHelper.ok(field, "success");
    }

    @RequestMapping("/getOptionFields")
    public ResponseBean<List<Map<String, Object>>> getOptionFields(String appAbbr) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        Collection<Entity> entitySet = EntityHelper.getEntitySet(appAbbr);
        boolean foundFlag = false;
        for (Entity entity : entitySet) {
            Collection<Field> fieldCollection = entity.getFieldSet();
            Map<String, Object> entityMap = new HashMap<>();
            entityMap.put("entityName", entity.getName());
            entityMap.put("entityLabel", entity.getLabel());
            List<Map<String, String>> fieldMapList = new ArrayList<>();
            foundFlag = false;
            for (Field field : fieldCollection) {
                if (field.getType() == FieldTypes.OPTION) {
                    foundFlag = true;
                    Map<String, String> fieldMap = new HashMap<>();
                    fieldMap.put("fieldName", field.getName());
                    fieldMap.put("fieldLabel", field.getLabel());
                    Boolean syncFlag = EntityHelper.isSyncOptionField(field);
                    fieldMap.put("syncFlag",  syncFlag ? "1" : "0");
                    if (syncFlag) {
                        OptionSyncModel optionSyncModel = field.getFieldViewModel().getOptionSyncModel();
                        Entity syncEntity = entityManagerService.getMetadataManager().getEntity(optionSyncModel.getEntityName());
                        Field syncField = syncEntity.getField(optionSyncModel.getFieldName());
                        fieldMap.put("syncEntityLabel", syncEntity.getLabel());
                        fieldMap.put("syncFieldLabel", syncField.getLabel());
                    }
                    fieldMapList.add(fieldMap);
                }
            }

            if (foundFlag) {
                entityMap.put("fieldList", fieldMapList);
                resultList.add(entityMap);
            }
        }

        return ResponseHelper.ok(resultList, "success");
    }

    @RequestMapping("/getOptionItems")
    public ResponseBean<List<Map<String, Object>>> getOptionItems(@RequestParam("entity") String entityName,
                                                                  @RequestParam("field") String fieldName) {
        List<OptionModel> optionModelList = optionManagerService.getOptionList(entityName, fieldName);
        List<Map<String, Object>> resultList = new ArrayList<>();
        optionModelList.forEach(om -> {
            Map<String, Object> optionMap = new HashMap<>();
            optionMap.put("label", om.getLabel());
            optionMap.put("value", om.getValue());
            optionMap.put("saved", Boolean.TRUE);
            resultList.add(optionMap);
        });
        return ResponseHelper.ok(resultList, "success");
    }

    @RequestMapping("/saveOptionItems")
    @SystemRight(SystemRightEnum.OPTION_MANAGE)
    public ResponseBean<Boolean> saveOptionItems(@RequestParam("entity") String entityName,
                                                 @RequestParam("field") String fieldName,
                                                 @RequestBody List<Map<String, Object>> optionItems) {
        List<KeyValueEntry<String, Integer>> optionList = new ArrayList<>();
        for (Map<String, Object> oi : optionItems) {
            KeyValueEntry<String, Integer> kv = new KeyValueEntry<String, Integer>((String) oi.get("label"),
                    (Integer) oi.get("value"));
            optionList.add(kv);
        }
        boolean result = optionManagerService.saveOptionList(entityName, fieldName, optionList);
        if (result) {
            return ResponseHelper.ok(Boolean.TRUE, "success");
        } else {
            return ResponseHelper.fail(Boolean.FALSE, "request failed");
        }
    }

    /**
     * 单选项是否可以被删除
     * @param entityName 实体名称
     * @param fieldName  字段名称
     * @param value      值
     * @return
     */
    @RequestMapping("/optionCanBeDeleted")
    @SystemRight(SystemRightEnum.OPTION_MANAGE)
    public ResponseBean<Boolean> optionCanBeDeleted(@RequestParam("entity") String entityName,
                                                 @RequestParam("field") String fieldName,
                                                 @RequestParam("value") String value) {
        boolean canBeDeleted = optionManagerService.optionCanBeDeleted(entityName, fieldName, value);
        return ResponseHelper.ok(canBeDeleted, "success");
    }

    @RequestMapping("/getTagFields")
    public ResponseBean<List<Map<String, Object>>> getTagFields(String appAbbr) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        Collection<Entity> entityCollection = EntityHelper.getEntitySet(appAbbr);
        boolean foundFlag = false;
        for (Entity entity : entityCollection) {
            Collection<Field> fieldCollection = entity.getFieldSet();
            Map<String, Object> entityMap = new HashMap<>();
            entityMap.put("entityName", entity.getName());
            entityMap.put("entityLabel", entity.getLabel());
            List<Map<String, String>> fieldMapList = new ArrayList<>();
            foundFlag = false;
            for (Field field : fieldCollection) {
                if (field.getType() == FieldTypes.TAG) {
                    foundFlag = true;
                    Map<String, String> fieldMap = new HashMap<>();
                    fieldMap.put("fieldName", field.getName());
                    fieldMap.put("fieldLabel", field.getLabel());
                    Boolean syncFlag = EntityHelper.isSyncTagField(field);
                    fieldMap.put("syncFlag",  syncFlag ? "1" : "0");
                    if (syncFlag) {
                        TagSyncModel tagSyncModel = field.getFieldViewModel().getTagSyncModel();
                        Entity syncEntity = entityManagerService.getMetadataManager().getEntity(tagSyncModel.getEntityName());
                        Field syncField = syncEntity.getField(tagSyncModel.getFieldName());
                        fieldMap.put("syncEntityLabel", syncEntity.getLabel());
                        fieldMap.put("syncFieldLabel", syncField.getLabel());
                    }
                    fieldMapList.add(fieldMap);
                }
            }

            if (foundFlag) {
                entityMap.put("fieldList", fieldMapList);
                resultList.add(entityMap);
            }
        }

        return ResponseHelper.ok(resultList, "success");
    }

    @RequestMapping("/getTagItems")
    public ResponseBean<List<Map<String, Object>>> getTagItems(@RequestParam("entity") String entityName,
                                                               @RequestParam("field") String fieldName) {
        List<TagModel> tagModelList = tagManagerService.getTagList(entityName, fieldName);
        List<Map<String, Object>> resultList = new ArrayList<>();
        tagModelList.forEach(tm -> {
            Map<String, Object> tagMap = new HashMap<>();
            tagMap.put("label", tm.getValue());
            tagMap.put("value", tm.getValue());
            tagMap.put("saved", Boolean.TRUE);
            resultList.add(tagMap);
        });
        return ResponseHelper.ok(resultList, "success");
    }

    @RequestMapping("/saveTagItems")
    @SystemRight(SystemRightEnum.TAG_MANAGE)
    public ResponseBean<Boolean> saveTagItems(@RequestParam("entity") String entityName,
                                              @RequestParam("field") String fieldName,
                                              @RequestBody List<Map<String, Object>> tagItems) {
        List<String> tagModelList = new ArrayList<>();
        tagItems.forEach(ti -> {
            tagModelList.add(String.valueOf(ti.get("value")));
        });
        boolean result = tagManagerService.saveTagList(entityName, fieldName, tagModelList);
        if (result) {
            return ResponseHelper.ok(Boolean.TRUE, "success");
        } else {
            return ResponseHelper.fail(Boolean.FALSE, "request failed");
        }
    }

    /**
     * 获取系统项结构
     * @return
     */
    @RequestMapping("/getSystemConstantTree")
    @SystemRight(SystemRightEnum.SYSTEM_CONSTANT_MANAGE)
    public ResponseBean<Map<String, List<Map<String,String>>>> getSystemConstantTree() {
        return ResponseHelper.ok(systemConstantService.getSystemConstantTree(), "success");
    }
    /**
     * 获取系统选项
     * @return
     */
    @RequestMapping("/getSystemConstants")
    public ResponseBean<List<Map<String, String>>> getSystemConstants(String systemName) {
        List<Map<String, String>> systemConstantBySystemName = systemConstantService.getSystemConstantBySystemName(systemName);

        return ResponseHelper.ok(systemConstantBySystemName, "success");
    }

    /**
     * 新增修改系统项
     * @param systemName
     * @param systemConstants
     * @return
     */
    @RequestMapping("/saveSystemConstants")
    @SystemRight(SystemRightEnum.SYSTEM_CONSTANT_MANAGE)
    public ResponseBean<Boolean> saveSystemConstants(String systemName,
                                                 @RequestBody List<Map<String, Object>> systemConstants) {
        List<KeyValueEntry<String,String>> systemConstantList = systemConstants.stream().map(map -> new KeyValueEntry<>((String)map.get("label"),(String) map.get("value"))).collect(Collectors.toList());
        boolean result = systemConstantService.saveSystemConstantList(systemName, systemConstantList);
        if (result) {
            return ResponseHelper.ok(Boolean.TRUE, "success");
        } else {
            return ResponseHelper.fail(Boolean.FALSE, "request failed");
        }
    }

    /**
     * 系统项是否可以被删除
     * @return
     */
    @RequestMapping("/systemConstantCanBeDeleted")
    @SystemRight(SystemRightEnum.SYSTEM_CONSTANT_MANAGE)
    public ResponseBean<Boolean> optionCanBeDeleted(String systemName,String systemValue) {
        //TODO 目前没有系统项不可删除，只是预留接口。
        return ResponseHelper.ok(true, "success");
    }

    /* Pojo类代码生成 */
    @RequestMapping("/genePojo")
    public ResponseBean<String> generatePojo(@RequestParam("entity") String entityName) {
        return null;
    }

    @RequestMapping("/getNavMenus")
    public ResponseBean<String> getNavMenus() {
        String menus = "{\"menu\":[{\"name\":\"home\",\"path\":\"/home\",\"meta\":{\"title\":\"首页\",\"icon\":\"el-icon-eleme-filled\",\"type\":\"menu\"},\"children\":[{\"name\":\"dashboard\",\"path\":\"/dashboard\",\"meta\":{\"title\":\"控制台\",\"icon\":\"el-icon-menu\",\"affix\":true},\"component\":\"home\"},{\"name\":\"userCenter\",\"path\":\"/usercenter\",\"meta\":{\"title\":\"个人信息\",\"icon\":\"el-icon-user\"},\"component\":\"userCenter\"}]},{\"name\":\"other\",\"path\":\"/other\",\"meta\":{\"title\":\"其他\",\"icon\":\"el-icon-more-filled\",\"type\":\"menu\"},\"children\":[{\"path\":\"/other/directive\",\"name\":\"directive\",\"meta\":{\"title\":\"指令\",\"icon\":\"el-icon-price-tag\",\"type\":\"menu\"},\"component\":\"other/directive\"},{\"path\":\"/other/viewTags\",\"name\":\"viewTags\",\"meta\":{\"title\":\"标签操作\",\"icon\":\"el-icon-files\",\"type\":\"menu\"},\"component\":\"other/viewTags\",\"children\":[{\"path\":\"/other/fullpage\",\"name\":\"fullpage\",\"meta\":{\"title\":\"整页路由\",\"icon\":\"el-icon-monitor\",\"fullpage\":true,\"hidden\":true,\"type\":\"menu\"},\"component\":\"other/fullpage\"}]}]}],\"permissions\":[\"list.add\",\"list.edit\",\"list.delete\"]}";
        return new ResponseBean<String>(200, null, "success", menus);
    }

    /**
     * 手动数据库备份
     * @return
     */
    @RequestMapping("/backupDB")
    @SystemRight(SystemRightEnum.BACKUP_DATABASE)
    public ResponseBean<String> backupDB() {
        if (systemSetting.getTrialVersionFlag()) {
            throw new ServiceException("当前为演示版本，功能暂不开放！");
        }
        if(databaseConfig.getDataBaseType() != DatabaseTypeEnum.MYSQL && StringUtils.isBlank(systemSetting.getDatabaseDumpPath())){
            throw new ServiceException("请先去系统配置-通用配置中设置备份命令地址。");
        }
       databaseService.backupDatabase();
       return new ResponseBean<String>(200, null, "success",null);
    }
    
    /**
     * 数据库备份列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/backup/log")
    @SystemRight(SystemRightEnum.BACKUP_DATABASE)
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.BackupDatabase);
        return new ResponseBean<>(200, null, "success", databaseService.queryListMap(requestBody));
    }

//    @RequestMapping("/autoBackupDatabase")
//    public ResponseBean<String> autoBackupDatabase() {
//       databaseService.autoBackupDatabase();
//       return new ResponseBean<String>(200, null, "success",null);
//    }


    /**
     * 获取主实体相关实体数据
     *
     * @param entityCode      实体code
     * @param queryMain       是否查询出主实体
     * @param queryReference  是否查询主实体引用的实体
     * @param queryReferenced 是否查询引用主实体的实体
     * @param querySystem     是否查询系统实体
     * @param queryBuiltIn    是否查询内置实体
     * @return
     */
    @RequestMapping("/queryEntityList")
    public ResponseBean<List<Map<String, Object>>> queryEntityList(int entityCode, boolean queryMain, boolean queryReference
            , boolean queryReferenced, boolean querySystem, boolean queryBuiltIn,@RequestParam(defaultValue = "1") int queryLevel) {
        List<Map<String, Object>> resultList = entityManagerService.queryEntityList(entityCode, queryMain, queryReference, queryReferenced, querySystem, queryBuiltIn,queryLevel);
        return ResponseHelper.ok(resultList, "success");
    }


    /**
     * 获取引用字段的明细实体
     * @param entityName 实体名称
     * @param fieldName 引用字段名称
     * @return
     */
    @RequestMapping("/queryEntityListByReferenceField")
    public ResponseBean<List<Map<String, Object>>> queryEntityListByReferenceField(String entityName,String fieldName) {
        return ResponseHelper.ok(entityManagerService.queryEntityListByReferenceField(entityName, fieldName), "success");
    }

    /**
     * 校验字段是否存在关键词
     *
     * @param keyword
     * @return
     */
    @GetMapping("/keyWordCheck")
    public ResponseBean<Boolean> keyWordCheck(String keyword) {
        return ResponseHelper.ok(MysqlKeywordHelper.containsKeyword(keyword));
    }

    /**
     * 是否含有明细实体或者是明细实体
     *
     * @return
     */
    @GetMapping("/hasDetailEntity")
    public ResponseBean hasDetailEntity(@RequestParam("entity") String entityName) {
        Entity entity = EntityHelper.getEntity(entityName);
        if (entity == null) {
            throw new IllegalArgumentException("实体" + entityName + "不存在!");
        }
        Entity mainEntity = entity.getMainEntity();
        Set<Entity> detailEntitySet = entity.getDetailEntitySet();
        if (mainEntity != null || detailEntitySet != null && !detailEntitySet.isEmpty()) {
            return ResponseHelper.ok(true);
        }
        return ResponseHelper.ok(false);
    }

    /**
     * 复制实体
     *
     * @return
     */
    @PostMapping("/copyEntity")
    public ResponseBean copyEntity(@RequestBody CopyEntityBody copyEntityBody) {
        entityManagerService.copyEntity(copyEntityBody);
        return ResponseHelper.ok();
    }

    /**
     * 导出实体
     * @return
     */
    @RequestMapping("/exportEntityData")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<String> exportEntityData(@RequestBody ExportEntityBody exportEntityBody) {
        ExportEntityData exportEntityData = entityManagerService.quertExportEntityData(exportEntityBody);
        return ResponseHelper.ok(JSON.toJSONString(exportEntityData));
    }
    /**
     * 导入实体
     * @return
     */
    @RequestMapping("/importEntityData")
    @SystemRight(SystemRightEnum.ENTITY_MANAGE)
    public ResponseBean<List<String>> importEntityData(MultipartFile file) throws IOException {
        List<String> errLog = entityManagerService.importEntityData(file.getInputStream());
        return ResponseHelper.ok(errLog);
    }


    /**
     * 刷新国际化配置
     *
     * @return
     */
    @PostMapping("/refreshMessageSource")
    public ResponseBean refreshMessageSource() {
        JsonMessageSource jsonMessageSource = SpringHelper.getBean(JsonMessageSource.class);
        jsonMessageSource.initMessage();
        return ResponseHelper.ok();
    }

    /**
     * 获取国际化目录
     *
     * @return
     */
    @GetMapping("/getMessageConfig")
    public ResponseBean<Object> getMessageConfig() {
        JsonMessageSource jsonMessageSource = SpringHelper.getBean(JsonMessageSource.class);
        return ResponseHelper.ok(jsonMessageSource.getConfigMap());
    }


}
