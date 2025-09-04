package cn.granitech.web.enumration;


import cn.granitech.web.pojo.filter.FilterItem;
import cn.hutool.core.util.NumberUtil;

/**
 * @Author lg
 * @Date 2023/7/3 11:19
 * @Description: 高级筛选 op转el表达式
 *
 * 已废弃
 *
 */
public enum OperationOfElEnum {


    LK("mel.like(%s,'%s')"),//包含
    NLK("!mel.like(%s,'%s')"),//不包含
    IN("mel.in(%s,'%s')"),//包含
    NIN("!mel.in(%s,'%s')"),//不包含

    EQ(" %s == %s ") {//一致

        @Override
        public String getSearch(FilterItem item) {
            String strSearch = super.getSearch();
            //非数字类型做处理
            if (!NumberUtil.isNumber(item.getValue())) {
                strSearch = " %s == '%s'";
            }
            return String.format(strSearch, item.getFieldName(), item.getValue());
        }
    }, NEQ(" %s != %s ") {//不一致

        @Override
        public String getSearch(FilterItem item) {
            String strSearch = super.getSearch();
            //非数字类型做处理
            if (!NumberUtil.isNumber(item.getValue())) {
                strSearch = " %s != '%s'";
            }
            return String.format(strSearch, item.getFieldName(), item.getValue());
        }
    }, GT(" %s > %s "),//大于
    LT(" %s < %s "),//小于
    GE(" %s >= %s "),//大于等于
    LE(" %s <= %s "),//小于等于
    BW(" ( %s >= %s &&  %s <= %s ) ") {//区间

        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getValue(), item.getFieldName(), item.getValue2());
        }
    },


    NL(" (empty %s OR %s = '') ") {//为空

        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getFieldName());
        }
    },

    NT(" (!empty %s AND %s != '') ") {//不为空

        @Override
        public String getSearch(FilterItem item) {
            return String.format(super.getSearch(), item.getFieldName(), item.getFieldName());
        }
    },


    BFD(" mel.dateDiff(%s) >= %s "),//..天前

    BFM(" mel.monthDiff(%s) >= %s "),//..月前

    BFY(" mel.yearDiff(%s) >= %s "),//..年前

    AFD(" mel.dateDiff(%s) <= -%s "),//..天后

    AFM(" mel.monthDiff(%s) <= -%s "),//..月后

    AFY(" mel.yearDiff(%s) <= -%s "),//..年后


    RED(" mel.between(mel.dateDiff(%s),0,%s)"),//最近..天

    REM(" mel.between(mel.monthDiff(%s),0,%s)"),//最近..月

    REY(" mel.between(mel.yearDiff(%s),0,%s)"),//最近..年

    FUD(" mel.between(mel.dateDiff(%s),%s,0)"),//未来..天

    FUM(" mel.between(mel.monthDiff(%s),%s,0)"),//未来..月

    FUY(" mel.between(mel.yearDiff(%s),%s,0)"),//未来..年


    YTA(" mel.dateDiff(%s) = 1 "),//昨天

    TDA(" mel.dateDiff(%s) = 0 "),//今天

    TTA(" mel.dateDiff(%s) = -1 "),//明天

    CUW(" mel.currentWeek(%s) "),//本周

    CUM(" mel.currentMonth(%s) "),//本月

    CUQ(" mel.currentSeason(%s) "),//本季度

    CUY(" mel.currentYear(%s) "),//本年

    SFU(" %s = CallerContext.getCallerId() "),//本人

    SFB(" %s = CallerContext.getDepartmentId() "),//本部门

    SFD(" departmentCheck(%s) "),//本部门及子部门


    ;


    private String search;

    OperationOfElEnum(String search) {
        this.search = search;
    }

    private final String getSearch() {
        return search;
    }

    public String getSearch(FilterItem item) {
        return String.format(search, item.getFieldName(), item.getValue());
    }
}
