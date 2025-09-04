package cn.granitech.util;


import cn.granitech.autoconfig.DatabaseConfig;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.web.enumration.DatabaseTypeEnum;

/**
 * 数据操作相关工具类
 */
public class DbHelper {

    /**
     * 获取数据源类型
     * @return
     */
    public static DatabaseTypeEnum getDataBaseType(){
        return SpringHelper.getBean(DatabaseConfig.class).getDataBaseType();
    }

    /**
     * 获取库名（模式名）
     * 目前只有达梦数据库可用
     * @return
     */
    public static String getDatabaseName(){
        return SpringHelper.getBean(DatabaseConfig.class).getDatabaseName();
    }



    /**
     * 根据当前数据源对 表名/字段名 做格式化处理
     * @return
     */
    public static String getQuotedIdentifier(String name){
        return SpringHelper.getBean(PersistenceManager.class).getDialect().getQuotedIdentifier(name);
    }

    /**
     * 将字符串转换为boolean
     * 不同的数据库boolean获取到的字符串不一样
     * @param str
     * @return
     */
    public static boolean toBoolean(String str){
        return str!=null && (str.equalsIgnoreCase("1") || str.equalsIgnoreCase("TRUE"));
    }


}
