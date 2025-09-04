package cn.granitech.web.enumration;


import cn.granitech.web.pojo.filter.FilterItem;

/**
 * @Author lg
 * @Date 2023/7/3 11:19
 * @Description: pgsql数据库高级筛选 op转sql
 */
public enum OperationPGEnum {


    NL(" (CONCAT(%s) LIKE '') "),//为空
    NT(" (CONCAT(%s) NOT LIKE '') "),//不为空

    DEQ(" DATE(%s) = DATE('%s') "),//时间格式的等于判断
    BFD(" DATE(%s) <= DATE_SUB(DATE(NOW()), INTERVAL %s DAY) "),//..天前
    BFM(" DATE(%s) <= DATE_SUB(DATE(NOW()), INTERVAL %s MONTH) "),//..月前
    BFY(" DATE(%s) <= DATE_SUB(DATE(NOW()), INTERVAL %s YEAR) "),//..年前

    AFD(" DATE(%s) >= DATE_SUB(DATE(NOW()), INTERVAL -%s DAY) "),//..天后

    AFM(" DATE(%s) >= DATE_SUB(DATE(NOW()), INTERVAL -%s MONTH) "),//..月后
    AFY(" DATE(%s) >= DATE_SUB(DATE(NOW()), INTERVAL -%s YEAR) "),//..年后

    RED(" DATE(%s) BETWEEN DATE_SUB(DATE(NOW()), INTERVAL %s DAY) and DATE(NOW()) "),//最近..天
    REM(" DATE(%s) BETWEEN DATE_SUB(DATE(NOW()), INTERVAL %s MONTH) and DATE(NOW()) "),//最近..月
    REY(" DATE(%s) BETWEEN DATE_SUB(DATE(NOW()), INTERVAL %s YEAR) and DATE(NOW()) "),//最近..年
    FUD(" DATE(%s) BETWEEN DATE(NOW()) and DATE_SUB(DATE(NOW()), INTERVAL -%s DAY) "),//未来..天
    FUM(" DATE(%s) BETWEEN DATE(NOW()) and DATE_SUB(DATE(NOW()), INTERVAL -%s MONTH) "),//未来..月
    FUY(" DATE(%s) BETWEEN DATE(NOW()) and DATE_SUB(DATE(NOW()), INTERVAL -%s YEAR) "),//未来..年

    YTA(" DATE(%s) = DATE(NOW()) -1"),//昨天
    TDA(" DATE(%s) = DATE(NOW()) "),//今天
    TTA(" DATE(%s) = DATE(NOW()) + 1 "),//明天

    CUW(" TO_CHAR(%s, 'YYYY/WW') = TO_CHAR(NOW(), 'YYYY/WW') "),//本周
    CUM(" TO_CHAR(%s, 'YYYY/MM') = TO_CHAR(NOW(), 'YYYY/MM') "),//本月
    CUQ(" TO_CHAR(%s, 'YYYY/Q') = TO_CHAR(NOW(), 'YYYY/Q') "),//本季度
    CUY(" TO_CHAR(%s, 'YYYY') = TO_CHAR(NOW(), 'YYYY') "),//本年
    ;


    private String search;

    OperationPGEnum(String search) {
        this.search = search;
    }

    private final String getSearch() {
        return search;
    }


    public String getSearch(FilterItem item) {
        return String.format(search, item.getFieldName(), item.getValue());
    }


    public static boolean contains(String name) {
        OperationPGEnum[] values = OperationPGEnum.values();
        for (OperationPGEnum value : values) {
            if(value.name().equals(name)){
                return true;
            }
        }
        return false;
    }


}
