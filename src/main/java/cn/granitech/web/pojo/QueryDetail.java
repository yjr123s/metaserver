package cn.granitech.web.pojo;

import cn.granitech.variantorm.pojo.Entity;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class QueryDetail {

    String entityName;

    String queryFields;

    String querySort;

    public QueryDetail() {
    }

    public QueryDetail(Entity entity) {
        this.entityName = entity.getName();
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getQueryFields(Entity entity) {
        if(queryFields == null || queryFields.isEmpty()){
            return String.join(",", entity.getFieldNames());
        }
        Set<String> fieldSet = Arrays.stream(queryFields.split(",")).filter(entity::containsField).collect(Collectors.toSet());
        fieldSet.add(entity.getIdField().getName());
        return String.join(",",fieldSet);
    }

    public void setQueryFields(String queryFields) {
        this.queryFields = queryFields;
    }

    public String getQuerySort() {
        return querySort;
    }

    public void setQuerySort(String querySort) {
        this.querySort = querySort;
    }
}
