package cn.granitech.web.pojo;

/**
 * @Author lg
 * @Date 2024/1/5 11:57
 * @Description: 数据统计
 */
public class ListQueryStatistics {

    /**
     * 展示名称
     */
    private String label;
    /**
     * 字段名称
     */
    private String fieldName;
    /**
     * 统计类型
     */
    private String calcMode;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getCalcMode() {
        return calcMode;
    }

    public void setCalcMode(String calcMode) {
        this.calcMode = calcMode;
    }
}
