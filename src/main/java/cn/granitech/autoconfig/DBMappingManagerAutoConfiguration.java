package cn.granitech.autoconfig;

import cn.granitech.util.UpgradeScriptHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.dbmapping.DBMappingManager;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.web.enumration.DatabaseTypeEnum;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/21 13:49
 * @Version: 1.0
 */

@Configuration
@EnableConfigurationProperties
public class DBMappingManagerAutoConfiguration {

    private final Logger log = LoggerFactory.getLogger(getClass());

    public static final String SETTING_VALUE = "settingValue";

    @Resource
    DataSource dataSource;

    @Resource
    PersistenceManager persistenceManager;

    @Resource
    DatabaseConfig databaseConfig;

    @Bean
    DBMappingManager dBMappingManager() throws Exception {
        upgradeDatabase();
        DBMappingManager dbMappingManager = new DBMappingManager(dataSource, persistenceManager.getMetadataManager(), 
                persistenceManager);
        
//        //输出元数据多语言翻译资源
//        outputMetadataResourceString(persistenceManager.getMetadataManager());
//        //输出导航菜单多语言翻译资源
//        outputNavMenuResourceString(persistenceManager);
        
        return dbMappingManager;
    }

    private void outputMetadataResourceString(MetadataManager mdm) {
        Map<String, String> rsMap = new LinkedHashMap<>();
        mdm.getEntitySet().stream().sorted(Comparator.comparing(Entity::getName)).forEach(entity -> {
            rsMap.put(entity.getName(), entity.getLabel());
            entity.getFieldSet().stream().sorted(Comparator.comparing(Field::getName)).forEach(field -> {
                rsMap.put(entity.getName() + "." + field.getName(), field.getLabel());
            });
        });

        // 将 Map 转换为 JSON 字符串
        String jsonString = JSON.toJSONString(rsMap, JSONWriter.Feature.PrettyFormat);
        // 将 JSON 字符串保存到文件
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("metadata.en-US.json"))) {
            writer.write(jsonString);
        } catch (IOException e) {
            log.error("Failed to write metadata resources to file", e);
        }
    }

    private void outputNavMenuResourceString(PersistenceManager pm) {
        //处理顶部菜单导航
        Map<String, String> rsMap = new LinkedHashMap<>();
        String filter = "applyType='TOP_NAV'";
        List<EntityRecord> topMenuList = pm.createRecordQuery().query(SystemEntities.LayoutConfig, filter, null, null,
                null, "layoutConfigId", "config");
        for (EntityRecord topMenu : topMenuList) {
            String configStr = topMenu.getFieldValue("config");
            try {
                // 解析 configStr 为 JSONArray
                JSONObject tmJsonObject = JSON.parseObject(configStr);
                JSONArray jsonArray = tmJsonObject.getJSONArray("navList");
                jsonArray.forEach(topItem -> {
                    if (topItem instanceof JSONObject) {
                        rsMap.put( "top." + ((JSONObject) topItem).getString("guid"),
                                ((JSONObject) topItem).getString("configName") );
                    }
                });
            } catch (Exception e) {
                log.error("Failed to parse configStr as JSON array", e);
            }
        }

            //处理左侧主菜单导航
        filter = "applyType='NAV'";
        List<EntityRecord> navMenuList = pm.createRecordQuery().query(SystemEntities.LayoutConfig, filter, null, null, 
                null, "layoutConfigId", "config");
        for (EntityRecord navMenu : navMenuList) {
            String configStr = navMenu.getFieldValue("config");
            try {
                // 解析 configStr 为 JSONArray
                JSONArray jsonArray = JSON.parseArray(configStr);
                jsonArray.forEach(menuItem -> {
                    if (menuItem instanceof JSONObject) {
                        JSONObject menuJsonObject = (JSONObject) menuItem;
                        rsMap.put("menu." + menuJsonObject.getString("guid"), menuJsonObject.getString("name"));
                        
                        //处理二级菜单
                        if (menuJsonObject.containsKey("children")) {
                            JSONArray childrenArray = menuJsonObject.getJSONArray("children");
                            childrenArray.forEach(subMenuItem -> {
                                if (subMenuItem instanceof JSONObject) {
                                    JSONObject subMenuJsonObject = (JSONObject) subMenuItem;
                                    rsMap.put("menu." + subMenuJsonObject.getString("guid"),
                                            subMenuJsonObject.getString("name"));
                                }
                            });
                        }
                    }
                });
            } catch (Exception e) {
                log.error("Failed to parse configStr as JSON array", e);
            }
        }

        // 将 Map 转换为 JSON 字符串
        String jsonString = JSON.toJSONString(rsMap, JSONWriter.Feature.PrettyFormat);
        // 将 JSON 字符串保存到文件
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("navmenu.en-US.json"))) {
            writer.write(jsonString);
        } catch (IOException e) {
            log.error("Failed to write metadata resources to file", e);
        }
    }
    
    /**
     * 升级数据库
     */
    public void upgradeDatabase() throws Exception {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        if (databaseConfig.getDataBaseType().equals(DatabaseTypeEnum.DM)) {
            jdbcTemplate.execute("COMMIT;");
            //达梦数据库
            try {
                //以 t_system_setting 表为准，不存在则执行初始化脚本
                jdbcTemplate.queryForList("select * from \"t_system_setting\";");
            } catch (DataIntegrityViolationException e) {
                log.info("---------Initialize DM Database---------");
                String[] sqlArray = UpgradeScriptHelper.readInitializeScript(UpgradeScriptHelper.INITIALIZE_PATH_DM).toString().split("\\n\\n");
                executeUpgradeSql(jdbcTemplate, sqlArray);
            }
            Map<String, Object> map = jdbcTemplate.queryForMap("select \"settingValue\" from \"t_system_setting\" where \"settingName\" = 'sqlVersion';");
            String sqlVersion = (String) map.get(SETTING_VALUE);
            Map<String, StringBuffer> scriptMap = UpgradeScriptHelper.readUpgradeScript(sqlVersion, UpgradeScriptHelper.UPGRADE_PATH_DM);
            List<String> versionList = scriptMap.keySet().stream().collect(Collectors.toList());
            Collections.reverse(versionList);
            for (String version : versionList) {
                log.info("upgrade Database:{}", version);
                executeUpgradeSqlByDm(jdbcTemplate, version, scriptMap.get(version).toString());
                sqlVersion = version;
            }
            log.info("sqlVersion:{}", sqlVersion);
        } else if (databaseConfig.getDataBaseType().equals(DatabaseTypeEnum.PG)) {
            //开启事务
            jdbcTemplate.execute("COMMIT;");
            //以 t_system_setting 表为准，不存在则执行初始化脚本
            Map<String, Object> existsMap = jdbcTemplate.queryForMap("SELECT EXISTS ( SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND TABLE_NAME = 't_system_setting' );");
            if (!((Boolean) existsMap.get("exists"))) {
                executeUpgradeSql(jdbcTemplate, UpgradeScriptHelper.readInitializeScript(UpgradeScriptHelper.INITIALIZE_PATH_PGSQL).toString());
            }
            //执行更新脚本
            Map<String, Object> map = jdbcTemplate.queryForMap("select settingValue from \"t_system_setting\" where settingName = 'sqlVersion';");
            String sqlVersion = (String) map.get(SETTING_VALUE);
            Map<String, StringBuffer> scriptMap = UpgradeScriptHelper.readUpgradeScript(sqlVersion, UpgradeScriptHelper.UPGRADE_PATH_PGSQL);
            List<String> versionList = scriptMap.keySet().stream().collect(Collectors.toList());
            Collections.reverse(versionList);
            for (String version : versionList) {
                log.info("upgrade Database:{}", version);
                executeUpgradeSqlByPg(jdbcTemplate, version, scriptMap.get(version).toString());
                sqlVersion = version;
            }
            log.info("sqlVersion:{}", sqlVersion);
        }else {
            //开启事务
            jdbcTemplate.execute("COMMIT;");
            try {
                //以 t_system_setting 表为准，不存在则执行初始化脚本
                Map<String, Object> map = jdbcTemplate.queryForMap("SHOW TABLES LIKE 't_system_setting';");
            } catch (EmptyResultDataAccessException e) {
                log.info("---------Initialize Database---------");
                executeUpgradeSql(jdbcTemplate, UpgradeScriptHelper.readInitializeScript().toString());
            }
            Map<String, Object> map = jdbcTemplate.queryForMap("SELECT settingValue FROM t_system_setting WHERE settingName = 'sqlVersion';");
            String sqlVersion = (String) map.get(SETTING_VALUE);
            Map<String, StringBuffer> scriptMap = UpgradeScriptHelper.readUpgradeScript(sqlVersion);
            List<String> versionList = scriptMap.keySet().stream().collect(Collectors.toList());
            Collections.reverse(versionList);
            for (String version : versionList) {
                log.info("upgrade Database:{}", version);
                executeUpgradeSql(jdbcTemplate, version, scriptMap.get(version));
                sqlVersion = version;
            }
            log.info("sqlVersion:{}", sqlVersion);
        }
    }

    /**
     * 执行sql更新脚本，同时更新版本号
     *
     * @param version
     * @param sql
     */
    public void executeUpgradeSql(JdbcTemplate jdbcTemplate, String version, StringBuffer sql) {
        StringBuffer executeSql = new StringBuffer();
        executeSql.append(sql).append("\n").append(String.format("UPDATE `t_system_setting` SET `settingValue`='%s' WHERE  `settingName`='sqlVersion';", version));
        executeUpgradeSql(jdbcTemplate, executeSql.toString());
    }

    /**
     * 执行达梦sql更新脚本，同时更新版本号
     *
     * @param version
     * @param sql
     */
    public void executeUpgradeSqlByDm(JdbcTemplate jdbcTemplate, String version, String sql) {
        String executeSql = String.format("UPDATE \"t_system_setting\" SET \"settingValue\" ='%s' WHERE  \"settingName\" = 'sqlVersion';", version);
        String[] sqlArray = sql.split("\\n\\n");
        String[] newArray = Arrays.copyOf(sqlArray, sqlArray.length + 1);
        newArray[newArray.length - 1] = executeSql;
        executeUpgradeSql(jdbcTemplate, newArray);
    }

    /**
     * 执行pgsql更新脚本，同时更新版本号
     *
     * @param version
     * @param sql
     */
    public void executeUpgradeSqlByPg(JdbcTemplate jdbcTemplate, String version, String sql) {
        String executeSql = String.format("UPDATE t_system_setting SET settingValue ='%s' WHERE  settingName = 'sqlVersion';", version);
        String[] sqlArray = sql.split("\\n\\n");
        String[] newArray = Arrays.copyOf(sqlArray, sqlArray.length + 1);
        newArray[newArray.length - 1] = executeSql;
        executeUpgradeSql(jdbcTemplate, newArray);
    }

    public void executeUpgradeSql(JdbcTemplate jdbcTemplate, String... sql) {
        PlatformTransactionManager platformTransactionManager = new DataSourceTransactionManager(dataSource);
        TransactionDefinition transactionDefinition = new DefaultTransactionDefinition();
        TransactionStatus transactionStatus = platformTransactionManager.getTransaction(transactionDefinition);
        sql = Arrays.stream(sql).filter(sqlTxt -> !StrUtil.isBlank(sqlTxt)).toArray(String[]::new);
        try {
            if (sql.length == 0) {
                return;
            } else {
                for (String sqlStr : sql) {
                    jdbcTemplate.execute(sqlStr);
                }
            }
            platformTransactionManager.commit(transactionStatus);
        } catch (Exception e) {
            platformTransactionManager.rollback(transactionStatus);
            throw e;
        }
    }


}
