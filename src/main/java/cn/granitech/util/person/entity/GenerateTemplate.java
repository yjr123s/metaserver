package cn.granitech.util.person.entity;

import cn.granitech.web.pojo.ListQueryRequestBody;

import java.util.List;
public class GenerateTemplate {
    //英文 实体名称
    private String englishEntityName;
    //中文 实体名称
    private String chineseEntityName;
    //显示 名称
    private String showEntityName;
    //是否为主表
    private Boolean whetherMainTable;
    //顺序
    private Integer order;
    //字段集合
    private List<String> fields;

    public String getEnglishEntityName() {
        return englishEntityName;
    }

    public void setEnglishEntityName(String englishEntityName) {
        this.englishEntityName = englishEntityName;
    }

    public String getChineseEntityName() {
        return chineseEntityName;
    }

    public void setChineseEntityName(String chineseEntityName) {
        this.chineseEntityName = chineseEntityName;
    }

    public String getShowEntityName() {
        return showEntityName;
    }

    public void setShowEntityName(String showEntityName) {
        this.showEntityName = showEntityName;
    }

    public Boolean getWhetherMainTable() {
        return whetherMainTable;
    }

    public void setWhetherMainTable(Boolean whetherMainTable) {
        this.whetherMainTable = whetherMainTable;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }

    public List<String> getFields() {
        return fields;
    }

    public void setFields(List<String> fields) {
        this.fields = fields;
    }
}
