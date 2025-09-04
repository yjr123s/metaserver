package cn.granitech.web.enumration;

/**
 * @Author lg
 * @Date 2023/9/26 14:38
 * @Description: 计算模式枚举
 */
public enum CalcModeEnum {


    /**
     * 求和
     */
    SUM("sum", "SUM(%s)",0),
    /**
     * 计数
     */
    COUNT("count", "COUNT(%s)",0),
    /**
     * 去重计数
     */
    COUNT_SET("countSet", "COUNT(DISTINCT %s)",0),
    /**
     * 平均值
     */
    AVERAGE("average", "AVG(%s)",0),
    /**
     * 最大值
     */
    MAX("max", "MAX(%s)",0),
    /**
     * 最小值
     */
    MIN("min", "MIN(%s)",0),
    /**
     * 拼接
     */
    CONCAT("concat", "GROUP_CONCAT(%s)",""),
    /**
     * 去重拼接
     */
    CONCAT_SET("concatSet", "GROUP_CONCAT(DISTINCT %s)",""),


    ;


    String calcMode;

    String calcSql;

    /**
     * 聚合数据未统计时，默认的统计值
     */
    Object defaultValue;


    CalcModeEnum(String calcMode, String calcSql) {
        this.calcMode = calcMode;
        this.calcSql = calcSql;
        this.defaultValue = null;
    }

    CalcModeEnum(String calcMode, String calcSql,Object defaultValue) {
        this.calcMode = calcMode;
        this.calcSql = calcSql;
        this.defaultValue = defaultValue;
    }


    public String getCalcSql(String name) {
        return String.format(this.calcSql, name);
    }

    /**
     * 根据计算名称获取计算枚举
     *
     * @param calcMode
     * @return
     */
    public static CalcModeEnum getCalcModeEnum(String calcMode) {
        CalcModeEnum[] calcModeEnums = CalcModeEnum.values();
        for (CalcModeEnum modeEnum : calcModeEnums) {
            if (modeEnum.calcMode.equals(calcMode)) {
                return modeEnum;
            }
        }
        return null;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }
}
