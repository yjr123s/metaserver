package cn.granitech.web.enumration;


import cn.granitech.util.DbHelper;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 时间处理sql枚举
 * 将原来仪表盘的年月日时间处理sql提取出来
 */
public enum DateFormatSqlEnum {


    /**
     * 查询年月日
     */
    YMD(1) {
        @Override
        String getSqlByMysql(String fieldName) {
            return "DATE_FORMAT(" + fieldName + ", '%Y年%m月%d日')";
        }

        @Override
        String getSqlByDM(String fieldName) {
            return "CONCAT_WS('',DATE_FORMAT(" + fieldName + ", '%Y'),'年',DATE_FORMAT(" + fieldName + ", '%m'),'月',DATE_FORMAT(" + fieldName + ", '%d'),'日')";
        }

        @Override
        String getSqlByPG(String fieldName) {
            return String.format("TO_CHAR(%s, 'YYYY年MM月DD日')",fieldName);
        }
    },


    /**
     * 查询年季度
     */
    YQ(2) {
        @Override
        String getSqlByMysql(String fieldName) {
            return "CONCAT(DATE_FORMAT(" + fieldName + ", '%Y年'), QUARTER(" + fieldName + "),\"季度\")";
        }

        @Override
        String getSqlByDM(String fieldName) {
            return "CONCAT_WS('',DATE_FORMAT(" + fieldName + ", '%Y'),'年',QUARTER(" + fieldName + "),'季度')";
        }
        @Override
        String getSqlByPG(String fieldName) {
            return String.format("TO_CHAR(%s, 'YYYY年Q季度')",fieldName);
        }
    },

    /**
     * 查询年月
     */
    YM(3) {
        @Override
        String getSqlByMysql(String fieldName) {
            return "DATE_FORMAT(" + fieldName + ", '%Y年%m月')";
        }

        @Override
        String getSqlByDM(String fieldName) {
            return "CONCAT_WS('',DATE_FORMAT(" + fieldName + ", '%Y'),'年',DATE_FORMAT(" + fieldName + ", '%m'),'月')";
        }
        @Override
        String getSqlByPG(String fieldName) {
            return String.format("TO_CHAR(%s, 'YYYY年MM月')",fieldName);
        }
    },

    /**
     * 查询年
     */
    Y(4) {
        @Override
        String getSqlByMysql(String fieldName) {
            return "DATE_FORMAT(" + fieldName + ", '%Y年')";
        }

        @Override
        String getSqlByDM(String fieldName) {
            return "CONCAT_WS('',DATE_FORMAT(" + fieldName + ", '%Y'),'年')";
        }

        @Override
        String getSqlByPG(String fieldName) {
            return String.format("TO_CHAR(%s, 'YYYY年')",fieldName);
        }
    },

    /**
     * 查询月
     */
    M(5) {
        @Override
        String getSqlByMysql(String fieldName) {
            return "DATE_FORMAT(" + fieldName + ", '%m月')";
        }

        @Override
        String getSqlByDM(String fieldName) {
            return "CONCAT_WS('',DATE_FORMAT(" + fieldName + ", '%m'),'月')";
        }
        @Override
        String getSqlByPG(String fieldName) {
            return String.format("TO_CHAR(%s, 'MM月')",fieldName);
        }
    },

    /**
     * 查询日
     */
    D(6) {
        @Override
        String getSqlByMysql(String fieldName) {
            return " DATE_FORMAT(" + fieldName + ", '%d日')";
        }

        @Override
        String getSqlByDM(String fieldName) {
            return "CONCAT_WS('',DATE_FORMAT(" + fieldName + ", '%d'),'日')";
        }
        @Override
        String getSqlByPG(String fieldName) {
            return String.format("TO_CHAR(%s, 'DD日')",fieldName);
        }
    },


    ;


    DateFormatSqlEnum(int typeCode) {
        this.typeCode = typeCode;
    }

    final int typeCode;

    public String getSql(String fieldName) {
        if (DbHelper.getDataBaseType() == DatabaseTypeEnum.DM) {
            return getSqlByDM(fieldName);
        }else if (DbHelper.getDataBaseType() == DatabaseTypeEnum.PG) {
            return getSqlByPG(fieldName);
        } else {
            return getSqlByMysql(fieldName);
        }
    }

    String getSqlByMysql(String fieldName) {
        return null;
    }

    String getSqlByDM(String fieldName) {
        return null;
    }
    String getSqlByPG(String fieldName) {
        return null;
    }

    public static DateFormatSqlEnum getEnumByCode(int code) {
        for (DateFormatSqlEnum dateFormatSqlEnum : DateFormatSqlEnum.values()) {
            if (dateFormatSqlEnum.typeCode == code) {
                return dateFormatSqlEnum;
            }
        }
        return null;
    }

}
