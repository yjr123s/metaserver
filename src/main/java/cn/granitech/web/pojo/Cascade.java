package cn.granitech.web.pojo;

/**
 * @Author lg
 * @Date 2023/9/8 10:30
 * @Description: 级联对象
 *
 * 用于级联删除，级联分配等 需要级联操作的场景
 */
public class Cascade {
    /**
     *  目标实体
     */
    private String entityName;
    /**
     *  关联字段
     */
    private String fieldName;
    /**
     *  是否一对多 （true代表目标实体是主实体引用的实体，false则相反）
     */
    private boolean isReferenced;


    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public boolean getIsReferenced() {
        return isReferenced;
    }

    public void setIsReferenced(boolean referenced) {
        isReferenced = referenced;
    }
}
