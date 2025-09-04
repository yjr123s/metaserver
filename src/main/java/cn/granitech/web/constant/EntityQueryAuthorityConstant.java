package cn.granitech.web.constant;

import java.util.HashMap;
import java.util.Map;

public class EntityQueryAuthorityConstant {
    /**
     * 全部数据可见
     */
    public static final Integer ALL = 1;

    /**
     * 仅本人数据可见
     */
    public static final Integer SELF = 2;

    /**
     * 所在单位的数据可见
     */
    public static final Integer ORG = 3;

    /**
     * 所在单位及子单位的数据可见
     */
    public static final Integer ORG_AND_SUB = 4;

    /**
     * 上级单位及以下（包含当前单位）
     */
    public static final Integer ANCESTOR_ORG_AND_SELF = 5;

    /**
     * 主体单位及以下
     */
    public static final Integer THE_MAIN_ENTITY_AND_BELOW = 6;

    /**
     *  主体单位及科室
     */
    public static final Integer THE_MAIN_UNITS_AND_DEPARTMENTS = 7;

    public static final Map<Integer, Integer> PRIORITY = new HashMap<>();

    static {
        PRIORITY.put(ALL, 1);
        PRIORITY.put(ANCESTOR_ORG_AND_SELF, 2);
        PRIORITY.put(ORG_AND_SUB, 3);
        PRIORITY.put(ORG, 4);
        PRIORITY.put(SELF, 5);
        PRIORITY.put(THE_MAIN_ENTITY_AND_BELOW, 6);
        PRIORITY.put(THE_MAIN_UNITS_AND_DEPARTMENTS, 7);
    }
}
