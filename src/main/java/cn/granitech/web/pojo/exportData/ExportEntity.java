package cn.granitech.web.pojo.exportData;

import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExportEntity {

    private String name;
    private String label;
    private String physicalName;
    private Integer entityCode;
    private boolean detailEntityFlag;
    private boolean layoutable;
    private boolean listable;
    private boolean authorizable;
    private boolean shareable;
    private boolean assignable;
    private String tags;
    private Map<String, String> extraAttrs;
    private Integer mainEntityCode;

    private List<ExportField> exportFieldList;


    public ExportEntity(){

    }

    public ExportEntity(Entity entity){
        this.name = entity.getName();
        this.label = entity.getLabel();
        this.physicalName = entity.getPhysicalName();
        this.entityCode = entity.getEntityCode();
        this.detailEntityFlag = entity.isDetailEntityFlag();
        this.layoutable = entity.isLayoutable();
        this.listable = entity.isListable();
        this.authorizable = entity.isAuthorizable();
        this.shareable = entity.isShareable();
        this.assignable = entity.isAssignable();
        this.tags = entity.getTags();
        this.extraAttrs = entity.getExtraAttrs();
        if(this.detailEntityFlag){
            this.mainEntityCode = entity.getMainEntity().getEntityCode();
        }
        this.exportFieldList = entity.getFieldSet().stream().map(ExportField::new).collect(Collectors.toList());
    }

    public Entity buildEntity(){
        Entity entity = new Entity();
        entity.setName(this.name);
        entity.setLabel(this.label);
        entity.setPhysicalName(this.physicalName);
        entity.setEntityCode(this.entityCode);
        entity.setDetailEntityFlag(this.detailEntityFlag);
        entity.setLayoutable(this.layoutable);
        entity.setListable(this.listable);
        entity.setAuthorizable(this.authorizable);
        entity.setShareable(this.shareable);
        entity.setAssignable(this.assignable);
        entity.setTags(this.tags);
        entity.setExtraAttrs(this.extraAttrs);
        return entity;
    }

    public Integer getMainEntityCode() {
        return mainEntityCode;
    }

    public void setMainEntityCode(Integer mainEntityCode) {
        this.mainEntityCode = mainEntityCode;
    }

    public List<ExportField> getExportFieldList() {
        return exportFieldList;
    }

    public void setExportFieldList(List<ExportField> exportFieldList) {
        this.exportFieldList = exportFieldList;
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

    public Integer getEntityCode() {
        return entityCode;
    }

    public void setEntityCode(Integer entityCode) {
        this.entityCode = entityCode;
    }

    public boolean isDetailEntityFlag() {
        return detailEntityFlag;
    }

    public void setDetailEntityFlag(boolean detailEntityFlag) {
        this.detailEntityFlag = detailEntityFlag;
    }

    public boolean isLayoutable() {
        return layoutable;
    }

    public void setLayoutable(boolean layoutable) {
        this.layoutable = layoutable;
    }

    public boolean isListable() {
        return listable;
    }

    public void setListable(boolean listable) {
        this.listable = listable;
    }

    public boolean isAuthorizable() {
        return authorizable;
    }

    public void setAuthorizable(boolean authorizable) {
        this.authorizable = authorizable;
    }

    public boolean isShareable() {
        return shareable;
    }

    public void setShareable(boolean shareable) {
        this.shareable = shareable;
    }

    public boolean isAssignable() {
        return assignable;
    }

    public void setAssignable(boolean assignable) {
        this.assignable = assignable;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Map<String, String> getExtraAttrs() {
        return extraAttrs;
    }

    public void setExtraAttrs(Map<String, String> extraAttrs) {
        this.extraAttrs = extraAttrs;
    }
}
