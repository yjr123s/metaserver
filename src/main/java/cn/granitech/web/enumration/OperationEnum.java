package cn.granitech.web.enumration;


import cn.granitech.business.service.AppService;
import cn.granitech.business.service.DepartmentService;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DbHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.pojo.filter.FilterItem;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/7/3 11:19
 * @Description: 高级筛选 op转sql
 */
public enum OperationEnum {



    LK(" %s LIKE '%%%s%%' "),//包含
    NLK(" %s NOT LIKE '%%%s%%' "),//不包含
    IN(" %s IN ('%s') "){//包含
        @Override
        public String getSearch(FilterItem item) {
            String[] arr = item.getValue().split(",");
            item.setValue(String.join("','",arr));
            return super.getSearch(item);
        }
    },
    NIN(" %s NOT IN (%s) "){//不包含
        @Override
        public String getSearch(FilterItem item) {
            String[] arr = item.getValue().split(",");
            item.setValue(String.join("','",arr));
            return super.getSearch(item);
        }
    },
    EQ(" %s = '%s' "),//一致
    NEQ(" %s != '%s' "),//不一致
    GT(" %s > '%s' "),//大于
    LT(" %s < '%s' "),//小于
    GE(" %s >= '%s' "),//大于等于
    LE(" %s <= '%s' "),//小于等于
    BW(" ( %s >= '%s' AND  %s <= '%s' ) "){//区间
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(),item.getFieldName(),item.getValue(),item.getFieldName(),item.getValue2());
        }
    },
    NL(" (%s IS NULL OR %s LIKE '') "){//为空
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(),item.getFieldName(),item.getFieldName());
        }
    },
    NT(" (%s IS NOT NULL AND %s NOT LIKE '') "){//不为空
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(),item.getFieldName(),item.getFieldName());
        }
    },

    DEQ(" date_format(%s, '%%Y-%%m-%%d' ) = '%s' "),//时间格式的等于判断

    BFD(" DATEDIFF(NOW(),%s) >= %s "),//..天前
    BFM(OperationEnum.MONTH_DIFF + " >= %s "),//..月前
    BFY(" (YEAR(NOW()) - YEAR(%s)) >= %s "),//..年前
    AFD(" DATEDIFF(NOW(),%s) <= -%s "),//..天后
    AFM(OperationEnum.MONTH_DIFF + " <= -%s "),//..月后
    AFY(" (YEAR(NOW()) - YEAR(%s)) <= -%s "),//..年后

    RED(" DATEDIFF(NOW(),%s) BETWEEN 0 AND %s "),//最近..天
    REM(OperationEnum.MONTH_DIFF+" BETWEEN 0 AND %s "),//最近..月
    REY(" (YEAR(NOW()) - YEAR(%s)) BETWEEN 0 AND %s "),//最近..年
    FUD(" DATEDIFF(NOW(),%s) BETWEEN 0 AND -%s "),//未来..天
    FUM(OperationEnum.MONTH_DIFF+" BETWEEN 0 AND -%s "),//未来..月
    FUY(" (YEAR(NOW()) - YEAR(%s)) BETWEEN 0 AND -%s "),//未来..年

    YTA(" DATEDIFF(NOW(),%s) = 1 "),//昨天
    TDA(" DATEDIFF(NOW(),%s) = 0 "),//今天
    TTA(" DATEDIFF(NOW(),%s) = -1 "),//明天
    CUW(" DATE_FORMAT(%s,'%%Y%%u') = DATE_FORMAT(NOW(),'%%Y%%u') "),//本周
    CUM(" DATE_FORMAT(%s,'%%Y%%m') = DATE_FORMAT(NOW(),'%%Y%%m') "),//本月
    CUQ(" CONCAT(YEAR(%s),QUARTER(%s)) = CONCAT(YEAR(NOW()),QUARTER(NOW())) "){//本季度
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(),item.getFieldName(),item.getFieldName());
        }
    },
    CUY(" YEAR(%s) = YEAR(NOW()) "),//本年

    SFU(" %s = '%s' "){//本人
        @Override
        public String getSearch(FilterItem item) {
            CallerContext caller = SpringHelper.getBean(CallerContext.class);
            item.setValue(caller.getCallerId());
            return super.getSearch(item);
        }
    },
    SFB(" %s = '%s' "){//本部门
        @Override
        public String getSearch(FilterItem item) {
            CallerContext caller = SpringHelper.getBean(CallerContext.class);
            item.setValue(caller.getDepartmentId());
            return super.getSearch(item);
        }
    },
    SFD(" %s in (%s) "){//本部门及子部门
        @Override
        public String getSearch(FilterItem item) {
            DepartmentService dServer = SpringHelper.getBean(DepartmentService.class);
            CallerContext caller = SpringHelper.getBean(CallerContext.class);
            List<String> childrenDepartment = dServer.getChildrenDepartment(caller.getDepartmentId());
            item.setValue("'" + String.join("','", childrenDepartment) + "'");
            return super.getSearch(item);
        }
    },
    BTD(" %s in (%s) "){//属于（部门专用）
        @Override
        public String getSearch(FilterItem item) {
            DepartmentService dServer = SpringHelper.getBean(DepartmentService.class);
            List<String> childrenDepartment = dServer.getChildrenDepartment(item.getValue());
            item.setValue("'" + String.join("','", childrenDepartment) + "'");
            return super.getSearch(item);
        }
    },
    NBTD(" %s not in (%s) "){//不属于（部门专用）
        @Override
        public String getSearch(FilterItem item) {
            DepartmentService dServer = SpringHelper.getBean(DepartmentService.class);
            List<String> childrenDepartment = dServer.getChildrenDepartment(item.getValue());
            item.setValue("'" + String.join("','", childrenDepartment) + "'");
            return super.getSearch(item);
        }
    },
    REF(" exists (select objectId from ReferenceListMap where fieldName like '%s' and objectId=_.%s and toId='%s') ") {//多引用字段查询
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getValue(), item.getValue2());
        }
    },
    NREF(" not exists (select objectId from ReferenceListMap where fieldName like '%s' and objectId=_.%s and toId='%s') ") {//多引用字段查询不包含
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getValue(), item.getValue2());
        }
    },
    REFNL(" not exists (select objectId from ReferenceListMap where fieldName like '%s' and objectId=_.%s) ") {//多引用字段查询为空
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getValue(), item.getValue2());
        }
    },
    REFNT(" exists (select objectId from ReferenceListMap where fieldName like '%s' and objectId=_.%s) ") {//多引用字段查询不为空
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getValue(), item.getValue2());
        }
    },
    REFU(null) {//多引用查询本人
        @Override
        public String getSearch(FilterItem item) {
            CallerContext caller = SpringHelper.getBean(CallerContext.class);
            item.setValue2(caller.getCallerId());
            return OperationEnum.REF.getSearch(item);
        }
    },
    REFD(null) {//多引用查询本部门
        @Override
        public String getSearch(FilterItem item) {
            CallerContext caller = SpringHelper.getBean(CallerContext.class);
            item.setValue2(caller.getDepartmentId());
            return OperationEnum.REF.getSearch(item);
        }
    },

    DISTINCT(" (%s IS NULL OR autoId IN ( SELECT MIN(autoId) FROM %s GROUP BY %s )) ") {//指定表去重
        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getValue(), item.getFieldName());
        }
    },
    APPROVED(" EXISTS (SELECT approvalHistoryId FROM ApprovalHistory WHERE approvalTaskId = _.approvalTaskId AND approver = '%s' AND nodeType != 2 ) ") {//审批历史是否存在
        @Override

        public String getSearch(FilterItem item) {
            CallerContext caller = SpringHelper.getBean(CallerContext.class);
            return String.format(super.getSearch(), caller.getCallerId());
        }
    },

    SQL(null){
        @Override
        public String getSearch(FilterItem item) {
            CallerContext caller = SpringHelper.getBean(CallerContext.class);
            if(caller.getCallerId() == null){
                return item.getValue();
            }
            return item.getValue().replace("[curUserId]",caller.getCallerId()).replace("[curDepartmentId]",caller.getDepartmentId());
        }
    }

    ;


    //获取月份差的sql,多处用到提取一下
    private final static String MONTH_DIFF = " TIMESTAMPDIFF(MONTH,DATE_FORMAT(%s, '%%Y-%%m-%%d'),DATE_FORMAT(NOW(), '%%Y-%%m-%%d')) ";

    private String search;

    OperationEnum(String search){
        this.search = search;
    }

    private final String getSearch() {
        return search;
    }


    public String getSearch(FilterItem item){
        return String.format(search, item.getFieldName(), item.getValue());
    }


}
