package cn.granitech.util;

import cn.hutool.core.comparator.VersionComparator;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * @Author lg
 * @Date 2023/11/15 11:53
 * @Description: 数据库更新脚本解析
 */
public class UpgradeScriptHelper {

    private final static String VERSION_SCRIPT = "--version:";

    //达梦脚本目录
    public final static String INITIALIZE_PATH_DM = "sql/dameng/metaServer_initialize.sql";
    public final static String UPGRADE_PATH_DM = "sql/dameng/metaServer_upgrade.sql";

    //pgSql脚本目录
    public final static String INITIALIZE_PATH_PGSQL = "sql/postgresql/metaServer_initialize.sql";
    public final static String UPGRADE_PATH_PGSQL = "sql/postgresql/metaServer_upgrade.sql";

    public final static String INITIALIZE_PATH_MYSQL = "sql/metaServer_initialize.sql";
    public final static String UPGRADE_PATH_MYSQL = "sql/metaServer_upgrade.sql";

    public static Map<String, StringBuffer> readUpgradeScript(String sqlVersion) throws IOException {
        return readUpgradeScript(sqlVersion,UPGRADE_PATH_MYSQL);
    }
    public static Map<String, StringBuffer> readUpgradeScript(String sqlVersion,String scriptPath) throws IOException {
        List<String> scriptList;
        try (InputStream inputStream = new ClassPathResource(scriptPath).getInputStream()) {
            scriptList = IOUtils.readLines(inputStream, "utf-8");
        }
        Map<String, StringBuffer> scriptMap = new LinkedHashMap<>();
        StringBuffer sqlScript = new StringBuffer();
        for (String script : scriptList) {
            if (StringUtils.isBlank(script)) {
                sqlScript.append(script).append("\n");
                continue;
            }
            script = script.trim();
            if (script.startsWith(VERSION_SCRIPT)) {
                String version = script.substring(VERSION_SCRIPT.length()).trim();
                if (VersionComparator.INSTANCE.compare(version, sqlVersion) <= 0) {
                    return scriptMap;
                }
                sqlScript = new StringBuffer();
                scriptMap.put(version, sqlScript);
            } else {
                sqlScript.append(script).append("\n");
            }
        }
        return scriptMap;
    }


    public static StringBuffer readInitializeScript() throws IOException {
        return readInitializeScript(null);
    }

    public static StringBuffer readInitializeScript(String scriptPath) throws IOException {
        String path = StringUtils.isNotBlank(scriptPath) ? scriptPath : INITIALIZE_PATH_MYSQL;

        List<String> scriptList;
        try (InputStream inputStream = new ClassPathResource(path).getInputStream()) {
            scriptList = IOUtils.readLines(inputStream, "utf-8");
        }
        StringBuffer sqlScript = new StringBuffer();
        for (String script : scriptList) {
            sqlScript.append(script).append("\n");
        }
        return sqlScript;
    }

}
