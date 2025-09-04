package cn.granitech.web.enumration;


import cn.granitech.business.service.DepartmentService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DbHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.web.pojo.filter.FilterItem;

import java.util.List;

/**
 * @Author lg
 * @Date 2023/7/3 11:19
 * @Description: 达梦数据库高级筛选 op转sql
 */
public enum OperationDMEnum {


    BFD(" DATEDIFF(\"dy\",%s,NOW()) >= %s "),//..天前
    BFM(" DATEDIFF(\"m\",%s,NOW()) >= %s "),//..月前
    BFY(" DATEDIFF(\"yy\",%s,NOW()) >= %s "),//..年前
    AFD(" DATEDIFF(\"dy\",%s,NOW()) <= -%s "),//..天后
    AFM(" DATEDIFF(\"m\",%s,NOW()) <= -%s "),//..月后
    AFY(" DATEDIFF(\"yy\",%s,NOW()) <= -%s "),//..年后

    RED(" DATEDIFF(\"dy\",%s,NOW()) BETWEEN 0 AND %s "),//最近..天
    REM(" DATEDIFF(\"m\",%s,NOW()) BETWEEN 0 AND %s "),//最近..月
    REY(" DATEDIFF(\"yy\",%s,NOW()) BETWEEN 0 AND %s "),//最近..年
    FUD(" DATEDIFF(\"dy\",%s,NOW()) BETWEEN 0 AND -%s "),//未来..天
    FUM(" DATEDIFF(\"m\",%s,NOW()) BETWEEN 0 AND -%s "),//未来..月
    FUY(" DATEDIFF(\"yy\",%s,NOW()) BETWEEN 0 AND -%s "),//未来..年

    YTA(" DATEDIFF(\"dy\",%s,NOW()) = 1 "),//昨天
    TDA(" DATEDIFF(\"dy\",%s,NOW()) = 0 "),//今天
    TTA(" DATEDIFF(\"dy\",%s,NOW()) = -1 "),//明天
    CUW(" DATEDIFF(\"wk\",%s,NOW()) = 0 "),//本周
    CUM(" DATEDIFF(\"m\",%s,NOW()) = 0 "),//本月
    CUQ(" DATEDIFF(\"qq\",%s,NOW()) = 0 ") {//本季度

        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getFieldName());
        }
    },
    CUY(" DATEDIFF(\"yy\",%s,NOW()) = 0 "),//本年

    ;


    private String search;

    OperationDMEnum(String search) {
        this.search = search;
    }

    private final String getSearch() {
        return search;
    }


    public String getSearch(FilterItem item) {
        return String.format(search, item.getFieldName(), item.getValue());
    }

    public static boolean contains(String name) {
        OperationDMEnum[] values = OperationDMEnum.values();
        for (OperationDMEnum value : values) {
            if(value.name().equals(name)){
                return true;
            }
        }
        return false;
    }


}
