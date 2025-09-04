package cn.granitech.autoconfig;

import cn.granitech.web.enumration.DatabaseTypeEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author lg
 * @Date 2023/12/11 10:39
 * @Description: TODO
 */
@Configuration
public class DatabaseConfig {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;


    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDriverClassName() {
        return driverClassName;
    }

    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }

    /**
     * 获取库名（模式名）
     * 目前只有达梦数据库可用
     * @return
     */
    public String getDatabaseName(){
        if(getDataBaseType() == DatabaseTypeEnum.DM){
            //正则表达式匹配 schema 参数的值
            Pattern pattern = Pattern.compile("schema=([^&]+)");
            Matcher matcher = pattern.matcher(getUrl());
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        return null;
    }

    public DatabaseTypeEnum getDataBaseType(){
        if(driverClassName.equals("dm.jdbc.driver.DmDriver")){
            return DatabaseTypeEnum.DM;
        }else if(driverClassName.equals("org.postgresql.Driver")){
            return DatabaseTypeEnum.PG;
        }else{
            //预期外的数据库类型就视为mysql
            return DatabaseTypeEnum.MYSQL;
        }
    }
}
