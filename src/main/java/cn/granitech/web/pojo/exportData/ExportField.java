package cn.granitech.web.pojo.exportData;

import cn.granitech.util.EntityHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ExportField {

    private int entityCode;
    private String name;
    private String label;
    private String physicalName;
    private FieldType type;

    private int displayOrder;
    private boolean nullable;
    private boolean creatable;
    private boolean updatable;
    private boolean idFieldFlag;
    private boolean nameFieldFlag;
    private boolean mainDetailFieldFlag;
    private boolean defaultMemberOfListFlag;
    private Map<String, String> extraAttrs;

    private List<Integer> referToCodeList;
    private FieldViewModel fieldViewModel;
    private List<ReferenceModel> referenceSetting;
    private List<OptionModel> optionList;
    private List<TagModel> tagList;

    public ExportField() {

    }

    public ExportField(Field field) {
        this.entityCode = field.getEntityCode();
        this.name = field.getName();
        this.label = field.getLabel();
        this.physicalName = field.getPhysicalName();
        this.type = field.getType();
        this.displayOrder = field.getDisplayOrder();
        this.nullable = field.isNullable();
        this.creatable = field.isCreatable();
        this.updatable = field.isUpdatable();
        this.idFieldFlag = field.isIdFieldFlag();
        this.nameFieldFlag = field.isNameFieldFlag();
        this.mainDetailFieldFlag = field.isMainDetailFieldFlag();
        this.defaultMemberOfListFlag = field.isDefaultMemberOfListFlag();

        this.extraAttrs = field.getExtraAttrs();
        if (field.getReferTo() != null && !field.getReferTo().isEmpty()) {
            this.referToCodeList = new ArrayList<>();
            field.getReferTo().forEach(entity -> referToCodeList.add(entity.getEntityCode()));
        }
        this.fieldViewModel = field.getFieldViewModel();
        this.referenceSetting = field.getReferenceSetting();

        PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);
        MetadataManager metadataManager = pm.getMetadataManager();

        if (field.getType() == FieldTypes.OPTION) {
            this.optionList = pm.getOptionCacheManager().getOptions(metadataManager.getEntity(this.entityCode).getName(), field.getName());
        }
        if (field.getType() == FieldTypes.TAG) {
            this.tagList = pm.getTagCacheManager().getTags(metadataManager.getEntity(this.entityCode).getName(), field.getName());
        }

    }

    public Field buildField(){
        Field field = new Field();
        field.setEntityCode(this.entityCode);
        field.setName(this.name);
        field.setLabel(this.label);
        field.setPhysicalName(this.physicalName);
        field.setType(FieldTypes.getType(this.type.getName()));
        field.setDisplayOrder(this.displayOrder);
        field.setNullable(this.nullable);
        field.setCreatable(this.creatable);
        field.setUpdatable(this.updatable);
        field.setIdFieldFlag(this.idFieldFlag);
        field.setNameFieldFlag(this.nameFieldFlag);
        field.setMainDetailFieldFlag(this.mainDetailFieldFlag);
        field.setDefaultMemberOfListFlag(this.defaultMemberOfListFlag);
        field.setExtraAttrs(this.extraAttrs);
        field.setFieldViewModel(this.fieldViewModel);
        field.setReferenceSetting(this.referenceSetting);

        if (this.getReferToCodeList() != null && !this.getReferToCodeList().isEmpty()) {
            PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);
            MetadataManager metadataManager = pm.getMetadataManager();
            field.setReferTo(this.getReferToCodeList().stream().map(metadataManager::getEntity).collect(Collectors.toSet()));
        }
        return field;
    }


    public List<OptionModel> getOptionList() {
        return optionList;
    }

    public void setOptionList(List<OptionModel> optionList) {
        this.optionList = optionList;
    }

    public List<TagModel> getTagList() {
        return tagList;
    }

    public void setTagList(List<TagModel> tagList) {
        this.tagList = tagList;
    }

    public int getEntityCode() {
        return entityCode;
    }

    public void setEntityCode(int entityCode) {
        this.entityCode = entityCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getPhysicalName() {
        return physicalName;
    }

    public void setPhysicalName(String physicalName) {
        this.physicalName = physicalName;
    }

    public FieldType getType() {
        return type;
    }

    public void setType(FieldType type) {
        this.type = type;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public boolean isNullable() {
        return nullable;
    }

    public void setNullable(boolean nullable) {
        this.nullable = nullable;
    }

    public boolean isCreatable() {
        return creatable;
    }

    public void setCreatable(boolean creatable) {
        this.creatable = creatable;
    }

    public boolean isUpdatable() {
        return updatable;
    }

    public void setUpdatable(boolean updatable) {
        this.updatable = updatable;
    }

    public boolean isIdFieldFlag() {
        return idFieldFlag;
    }

    public void setIdFieldFlag(boolean idFieldFlag) {
        this.idFieldFlag = idFieldFlag;
    }

    public boolean isNameFieldFlag() {
        return nameFieldFlag;
    }

    public void setNameFieldFlag(boolean nameFieldFlag) {
        this.nameFieldFlag = nameFieldFlag;
    }

    public boolean isMainDetailFieldFlag() {
        return mainDetailFieldFlag;
    }

    public void setMainDetailFieldFlag(boolean mainDetailFieldFlag) {
        this.mainDetailFieldFlag = mainDetailFieldFlag;
    }

    public boolean isDefaultMemberOfListFlag() {
        return defaultMemberOfListFlag;
    }

    public void setDefaultMemberOfListFlag(boolean defaultMemberOfListFlag) {
        this.defaultMemberOfListFlag = defaultMemberOfListFlag;
    }

    public Map<String, String> getExtraAttrs() {
        return extraAttrs;
    }

    public void setExtraAttrs(Map<String, String> extraAttrs) {
        this.extraAttrs = extraAttrs;
    }

    public List<Integer> getReferToCodeList() {
        return referToCodeList;
    }

    public void setReferToCodeList(List<Integer> referToCodeList) {
        this.referToCodeList = referToCodeList;
    }

    public FieldViewModel getFieldViewModel() {
        return fieldViewModel;
    }

    public void setFieldViewModel(FieldViewModel fieldViewModel) {
        this.fieldViewModel = fieldViewModel;
    }

    public List<ReferenceModel> getReferenceSetting() {
        return referenceSetting;
    }

    public void setReferenceSetting(List<ReferenceModel> referenceSetting) {
        this.referenceSetting = referenceSetting;
    }
}
