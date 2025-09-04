package cn.granitech.business.service.entity;

import java.util.List;

/**
 * 自定义sql配置
 */
public class CustomSqlConfiguration {
    public static final Integer UNIT_DIMENSION=1;//单位维度
    public static final Integer DEPARTMENT_DIMENSION=2;//部门维度
    //根据哪个实体来做权限
    private String entityName;
    //权限字段名称
    private List<String> permissionFieldName;
    //根据什么维度做权限
    private Integer dimension; //默认单位
    //是否返回多条
    private Boolean returnMultiple; //默认返回多条

    public Boolean getReturnMultiple() {
        return returnMultiple;
    }

    public void setReturnMultiple(Boolean returnMultiple) {
        this.returnMultiple = returnMultiple;
    }

    public List<String> getPermissionFieldName() {
        return permissionFieldName;
    }

    public void setPermissionFieldName(List<String> permissionFieldName) {
        this.permissionFieldName = permissionFieldName;
    }

    public Integer getDimension() {
        return UNIT_DIMENSION;
    }

    public void setDimension(Integer dimension) {
        this.dimension = dimension;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public CustomSqlConfiguration(String entityName, List<String> permissionFieldName, Integer dimension, Boolean returnMultiple) {
        this.entityName = entityName;
        this.permissionFieldName = permissionFieldName;
        this.dimension = dimension;
        this.returnMultiple = returnMultiple;
    }

    public CustomSqlConfiguration(String entityName, List<String> permissionFieldName) {
        this.entityName = entityName;
        this.permissionFieldName = permissionFieldName;
        this.returnMultiple = true;
        this.dimension = UNIT_DIMENSION;
    }
    public CustomSqlConfiguration(String entityName, List<String> permissionFieldName, Boolean returnMultiple) {
        this.entityName = entityName;
        this.permissionFieldName = permissionFieldName;
        this.returnMultiple = returnMultiple;
        this.dimension = UNIT_DIMENSION;
    }

    public CustomSqlConfiguration() {
    }
}
