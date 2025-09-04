package cn.granitech.web.pojo.filter;

/**
 * 排序过滤
 *
 * @author Kan XiangGui
 * @date 2023-07-10
 * @Description
 */
public class SortFilter {
    /**
     * 字段名称
     */
    private String fieldName;
    /**
     * 排序类型
     */
    private String type;

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
