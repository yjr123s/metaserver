package cn.granitech.web.pojo;

import cn.granitech.util.EntityHelper;
import cn.granitech.util.FilterHelper;
import cn.granitech.util.MetadataHelper;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.pojo.filter.Filter;
import cn.granitech.web.pojo.filter.FilterItem;
import cn.granitech.web.pojo.filter.SortFilter;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/11/11 15:41
 * @Version: 1.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ListQueryRequestBody {

    private String mainEntity;

    private String fieldsList;

    /**
     * 快速查询
     */
    private String quickFilter;

    /**
     * 模块名称
     */
    private String modelName;

    /**
     * 筛选
     * 常规筛选，用户自行在页面设置筛选条件
     */
    private Filter filter;

    /**
     * 常用筛选
     * 事先配置好的常用筛选，用户可在下拉框中选择
     */
    private Filter advFilter;

    /**
     * 内置筛选
     * 用于数据详情弹框 > 引用页签 > 列表页查看
     * 页面使用了内置查询，会在页面上显示 “当前数据已过滤”
     */
    private Filter builtInFilter;

    /**
     * 默认筛选
     * 列表查询默认筛选，用户无法修改去除该筛选。
     * 有权限的人可以配置
     */
    private Filter defaultFilter;

    /**
     * 其他过滤器
     * 列表其他筛选项
     */
    private List<Filter> otherFilters;

    /**
     * 筛选sql
     * 使用easySql格式
     */
    private String filterEasySql;

    private Integer pageSize;

    private Integer pageNo;

    /**
     * 排序过滤
     */
    private List<SortFilter> sortFields;


    /**
     * 列表数据统计
     */
    private List<ListQueryStatistics> statistics;


    public QuerySchema querySchema() {
        Entity entity = EntityHelper.getEntity(mainEntity);
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(mainEntity);
        if(fieldsList != null && !fieldsList.isEmpty()){
            querySchema.setSelectFields(MetadataHelper.entityFieldFilter(entity,fieldsList));
        }else{
            querySchema.setSelectFields(entity.getFieldSet().stream().map(Field::getName).collect(Collectors.joining(",")));
        }

        //清理已删除的字段
        if(ObjectUtil.isNotNull(advFilter) && CollUtil.isNotEmpty(advFilter.getItems())){
            List<FilterItem> filterItems = advFilter.getItems().stream().filter(item -> StringUtils.isNotBlank(MetadataHelper.entityFieldFilter(entity, item.getFieldName()))).collect(Collectors.toList());
            advFilter.setItems(filterItems);
        }

        querySchema.setFilter(FilterHelper.toFilter(entity, getFilter(), advFilter,builtInFilter,defaultFilter,otherFilters, quickFilter, modelName, filterEasySql));

        //清理已删除的字段
        if(CollUtil.isNotEmpty(sortFields)){
            sortFields = sortFields.stream().filter(sortField -> StringUtils.isNotBlank(MetadataHelper.entityFieldFilter(entity,sortField.getFieldName()))).collect(Collectors.toList());
        }
        querySchema.setSort(FilterHelper.toSortFilter(sortFields));
        return querySchema;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Filter getDefaultFilter() {
        return defaultFilter;
    }

    public void setDefaultFilter(Filter defaultFilter) {
        this.defaultFilter = defaultFilter;
    }

    public Pagination pagination() {
        return (pageNo != null && pageSize != null)?new Pagination(pageNo, pageSize):null;
    }

    public List<Filter> getOtherFilters() {
        return otherFilters;
    }

    public void setOtherFilters(List<Filter> otherFilters) {
        this.otherFilters = otherFilters;
    }

    public Filter getBuiltInFilter() {
        return builtInFilter;
    }

    public void setBuiltInFilter(Filter builtInFilter) {
        this.builtInFilter = builtInFilter;
    }

    public Filter getAdvFilter() {
        return advFilter;
    }

    public void setAdvFilter(Filter advFilter) {
        this.advFilter = advFilter;
    }

    public String getQuickFilter() {
        return quickFilter;
    }

    public void setQuickFilter(String quickFilter) {
        this.quickFilter = quickFilter;
    }

    public String getMainEntity() {
        return mainEntity;
    }

    public void setMainEntity(String mainEntity) {
        this.mainEntity = mainEntity;
    }

    public String getFieldsList() {
        return fieldsList;
    }

    public void setFieldsList(String fieldsList) {
        this.fieldsList = fieldsList;
    }

    public Filter getFilter() {
        return filter;
    }

    public void setFilter(Filter filter) {
        this.filter = filter;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public List<SortFilter> getSortFields() {
        return sortFields;
    }

    public void setSortFields(List<SortFilter> sortFields) {
        this.sortFields = sortFields;
    }

    public List<ListQueryStatistics> getStatistics() {
        return statistics;
    }

    public void setStatistics(List<ListQueryStatistics> statistics) {
        this.statistics = statistics;
    }

    public String getFilterEasySql() {
        return filterEasySql;
    }

    public void setFilterEasySql(String filterEasySql) {
        this.filterEasySql = filterEasySql;
    }
}
