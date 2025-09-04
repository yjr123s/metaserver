package cn.granitech.web.pojo.chart;

import java.util.Objects;

/**
 * @Author lg
 * @Date 2023/9/26 15:36
 * @Description: 图表轴
 */
public class ChartAxis {


    /**
     * 展示名称
     */
    private String label;
    /**
     * 字段名称
     */
    private String fieldName;

    /**
     * 排序规则
     */
    private String sort;

    /**
     * 统计类型
     */
    private String calcMode;

    /**
     * 是否是 纬度（列）
     * 数据透视表使用
     */
    private boolean columns;

    /**
     * 数据格式化
     */
    private AxisFormat axisFormat;


    /**
     * 时间格式处理
     * 1 - 年月日
     * 2 - 年季度
     * 3 - 年月
     * 4 - 年
     * 5 - 月
     * 6 - 日
     */
    private Integer dateFormat;



    public ChartAxis() {
    }


    public ChartAxis(String label, String fieldName, String sort, String calcMode) {
        this.label = label;
        this.fieldName = fieldName;
        this.sort = sort;
        this.calcMode = calcMode;
    }


    public Integer getDateFormat() {
        return dateFormat == null ? 0 : dateFormat;
    }

    public void setDateFormat(Integer dateFormat) {
        this.dateFormat = dateFormat;
    }

    public boolean isColumns() {
        return columns;
    }

    public void setColumns(boolean columns) {
        this.columns = columns;
    }

    public String getLabel() {
        return label;
    }


    public AxisFormat getAxisFormat() {
        return axisFormat;
    }

    public void setAxisFormat(AxisFormat axisFormat) {
        this.axisFormat = axisFormat;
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

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public String getCalcMode() {
        return calcMode;
    }

    public void setCalcMode(String calcMode) {
        this.calcMode = calcMode;
    }
}
