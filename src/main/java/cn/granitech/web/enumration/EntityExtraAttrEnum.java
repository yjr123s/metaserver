package cn.granitech.web.enumration;

import cn.granitech.variantorm.pojo.Entity;

/**
 * 实体附加属性 统一管理
 */
public enum EntityExtraAttrEnum {


    /**
     * 明细实体的排序字段设置
     * value是排序字段名
     */
    DISPLAY_ORDER_FIELD("displayOrderFieldForDetailEntity"),


    /**
     *自动排序
     */
    AUTO_DISPLAY_ORDER("detailEntityAutoDisplayOrder"),


    /**
     * 是否按顺序排序
     */
    DISPLAY_ORDER_IS_ASC("detailEntityDisplayOrderIsAsc"),


    ;

    String name;

    EntityExtraAttrEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAttribute(Entity entity) {
        return getAttribute(entity,null);
    }

    public String getAttribute(Entity entity,String defaultValue) {
        if(entity == null || entity.getExtraAttrs() == null || !entity.getExtraAttrs().containsKey(this.name)){
            return null;
        }
        return entity.getExtraAttrs().get(this.name);
    }

    public Boolean getBooleanAttribute(Entity entity,Boolean defaultValue) {
        String attribute = getAttribute(entity);
        if(attribute == null){
            return defaultValue;
        }
        return  Boolean.parseBoolean(attribute);
    }

}
