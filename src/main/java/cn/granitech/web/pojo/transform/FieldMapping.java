package cn.granitech.web.pojo.transform;

/**
 * 字段映射
 */
public class FieldMapping {


    //固定值
    public final static String TO_FIXED = "toFixed";
    //计算公式
    public final static String FOR_COMPILE = "forCompile";
    //置空
    public final static String TO_NULL = "toNull";
    //字段值
    public final static String FOR_FIELD = "forField";

    /**
     * 源字段
     */
    private String sourceField;
    /**
     * 更新内容
     */
    private String targetField;
    /**
     * 更新逻辑
     */
    private String updateMode;

    public String getSourceField() {
        return sourceField;
    }

    public void setSourceField(String sourceField) {
        this.sourceField = sourceField;
    }

    public String getTargetField() {
        return targetField;
    }

    public void setTargetField(String targetField) {
        this.targetField = targetField;
    }

    public String getUpdateMode() {
        return updateMode;
    }

    public void setUpdateMode(String updateMode) {
        this.updateMode = updateMode;
    }
}
