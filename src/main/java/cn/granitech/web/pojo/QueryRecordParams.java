package cn.granitech.web.pojo;

import cn.granitech.variantorm.pojo.Entity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class QueryRecordParams {

    /**
     * 查询明细实体
     */
    List<QueryDetail> queryDetailList;

//    public QueryRecordParams(Entity mainEntity){
//        this.queryDetailList = mainEntity.getDetailEntitySet().stream().map(QueryDetail::new).collect(Collectors.toList());
//    }

    public List<QueryDetail> getQueryDetailList() {
        return queryDetailList;
    }

    public List<QueryDetail> getQueryDetailList(Entity mainEntity) {
        if(queryDetailList == null || queryDetailList.isEmpty()){
            return  mainEntity.getDetailEntitySet().stream().map(QueryDetail::new).collect(Collectors.toList());
        }
        return queryDetailList;
    }

    public void setQueryDetailList(List<QueryDetail> queryDetailList) {
        this.queryDetailList = queryDetailList;
    }
}

