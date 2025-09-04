package cn.granitech.web.pojo;

import cn.granitech.web.pojo.filter.Filter;

import java.util.List;

/**
 * @Author lg
 * @Date 2024/1/31 10:23
 * @Description: 查询分组body
 */
public class GroupQueryRequestBody {


    private String entityName;

    private String groupField;

    private String filterEasySql;

    private List<Filter> filterList;

    public String getFilterEasySql() {
        return filterEasySql;
    }

    public void setFilterEasySql(String filterEasySql) {
        this.filterEasySql = filterEasySql;
    }

    public List<Filter> getFilterList() {
        return filterList;
    }

    public void setFilterList(List<Filter> filterList) {
        this.filterList = filterList;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getGroupField() {
        return groupField;
    }

    public void setGroupField(String groupField) {
        this.groupField = groupField;
    }
}
