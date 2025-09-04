package cn.granitech.util;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.enumration.DatabaseTypeEnum;
import cn.granitech.web.pojo.filter.Filter;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * sql相关工具类
 */
public class EasySqlHelper {


    /**
     * 获取校验sql
     * 传入多个条件，生成校验 entityId 对应的数据，是否符合条件的sql
     *
     * @param entity     实体
     * @param entityId   实体id
     * @param filterList 条件集合
     * @return sql
     */
    public static StringBuffer getCheckSql(Entity entity, ID entityId, List<Filter> filterList) {
        StringBuffer easySql = new StringBuffer("SELECT ");
        for (int i = 0; i < filterList.size(); i++) {
            if (filterList.get(i) == null) {
                easySql.append(" TRUE AS ");
            } else {
                String filter = FilterHelper.toFilter(filterList.get(i));
                if(StringUtils.isBlank(filter)){
                    easySql.append(" TRUE AS ");
                }else{
                    if(DbHelper.getDataBaseType() == DatabaseTypeEnum.DM){
                        easySql.append(" case when ( ").append(filter).append(" ) then 1 else 0 end AS ");
                    }else{
                        easySql.append(" ( ").append(filter).append(" ) AS ");
                    }
                }
            }
            easySql.append("\"").append(i).append("\" ,");
        }
        //删除最后一个逗号
        easySql.delete(easySql.length() - 1, easySql.length());
        easySql.append(" FROM ").append(entity.getName()).append(" WHERE ").append(entity.getIdField().getName()).append(" = ").append("'").append(entityId.getId()).append("'");
        return easySql;
    }


}
