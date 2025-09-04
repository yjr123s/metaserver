package cn.granitech.util.person.entity;

/**
 * 一对一数据源查询条件
 */
public class ReferenceDataQuery {
    private String entityName;
    private String sql;

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }
}
