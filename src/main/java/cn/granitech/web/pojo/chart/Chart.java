package cn.granitech.web.pojo.chart;

import cn.granitech.web.pojo.filter.Filter;

import java.util.List;

/**
 * @Author lg
 * @Date 2023/9/26 14:17
 * @Description: 统计图表 实体类
 */
public class Chart {

    /**
     * 数字类型
     */
    public static final String CHART_TYPE_NUMBER = "number";
    /**
     * 表格类型
     */
    public static final String CHART_TYPE_TABLE = "table";
    /**
     * 轴类型(折线图，柱状图)
     */
    public static final String CHART_TYPE_AXIS = "axis";
    /**
     * 饼图类型
     */
    public static final String CHART_TYPE_PIE = "pie";



    /**
     * 纬度 一般用于维度的区分
     */
    private List<ChartAxis> latitude;
    /**
     * 经度 一般用于数字的统计
     */
    private List<ChartAxis> longitude;
    /**
     * 实体名称
     */
    private String entityName;
    /**
     * 筛选条件
     */
    private Filter filter;
    /**
     * 图标类型
     */
    private String chartType;
    /**
     * 不判断权限
     */
    private boolean noPrivileges;


    public Chart() {
    }

    public Chart(String entityName, Filter filter, String chartType,List<ChartAxis> latitude, List<ChartAxis> longitude, boolean noPrivileges) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.entityName = entityName;
        this.filter = filter;
        this.chartType = chartType;
        this.noPrivileges = noPrivileges;
    }

    public String getChartType() {
        return chartType;
    }

    public void setChartType(String chartType) {
        this.chartType = chartType;
    }

    public boolean isNoPrivileges() {
        return noPrivileges;
    }

    public void setNoPrivileges(boolean noPrivileges) {
        this.noPrivileges = noPrivileges;
    }

    public List<ChartAxis> getLatitude() {
        return latitude;
    }

    public void setLatitude(List<ChartAxis> latitude) {
        this.latitude = latitude;
    }

    public List<ChartAxis> getLongitude() {
        return longitude;
    }

    public void setLongitude(List<ChartAxis> longitude) {
        this.longitude = longitude;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public Filter getFilter() {
        return filter;
    }

    public void setFilter(Filter filter) {
        this.filter = filter;
    }
}

