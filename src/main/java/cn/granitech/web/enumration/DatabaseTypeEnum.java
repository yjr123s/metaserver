package cn.granitech.web.enumration;

/**
 * 数据库类型
 */
public enum DatabaseTypeEnum {


    /**
     * mysql
     */
    MYSQL("mysql"),


    /**
     * 达梦
     */
    DM("dameng"),


    /**
     * postgresql
     */
    PG("pgsql");


    String name;

    DatabaseTypeEnum(String name){
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
