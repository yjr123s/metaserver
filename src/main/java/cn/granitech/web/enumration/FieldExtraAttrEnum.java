package cn.granitech.web.enumration;

import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;

/**
 * 实体附加属性 统一管理
 */
public enum FieldExtraAttrEnum {


    /**
     * 只能触发器修改
     * value是排序字段名
     */
    ONLY_UPDATE_BY_TRIGGER("onlyUpdateByTrigger")

    ;

    String name;

    FieldExtraAttrEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAttribute(Field field) {
        if(field == null || field.getExtraAttrs() == null || !field.getExtraAttrs().containsKey(this.name)){
            return null;
        }
        return field.getExtraAttrs().get(this.name);
    }



}
