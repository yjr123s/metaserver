package cn.granitech.business.service.database;

import cn.granitech.autoconfig.DatabaseConfig;
import cn.granitech.business.service.BaseService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.DbHelper;
import cn.granitech.util.FilterHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.UploadItem;
import cn.granitech.web.enumration.DatabaseTypeEnum;
import cn.granitech.web.pojo.UploadDir;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.filter.Filter;
import cn.granitech.web.pojo.filter.FilterItem;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.system.OsInfo;
import cn.hutool.system.SystemUtil;
import com.alibaba.fastjson2.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Paths;
import java.util.*;

/**
 * @Author lg
 * @Date 2023/12/8 11:22
 * @Description: 数据库操作
 */
@Service
public class DatabaseService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());


    private final String MYSQL_SCHEME = "mysql://";

    private final String DUMP_WINDOWS = "sql/backup/mysqldump.exe";
    private final String DUMP_LINUX = "sql/backup/mysqldump";
    private final String DUMP_MAC = "sql/backup/mysqldump_mac";

    private final String BACKUP_SQL_PATH = "/backup/";

    @Resource
    DatabaseConfig databaseConfig;

    @Resource
    UploadDir uploadDir;

    @Resource
    SystemSetting systemSetting;

    @Resource
    DMDatabaseService dmDatabaseService;

    @Resource
    PGDatabaseService pgDatabaseService;

    @Scheduled(cron = "0 0 3 * * ? ")
    public void autoBackupDatabase() {
        if (systemSetting.getAutoBackup() == null || !systemSetting.getAutoBackup()) {
            return;
        }
        String backupCycle = systemSetting.getBackupCycle();
        int backupCycleNum = (StringUtils.isNotBlank(backupCycle) && NumberUtil.isNumber(backupCycle)) ? NumberUtil.toBigDecimal(backupCycle).intValueExact() : 1;
        if(DateUtil.date().getTime() / 1000 / 60 / 60 / 24 % backupCycleNum != 0){
            return;
        }

        log.info("开始自动备份{}数据库.............",DbHelper.getDataBaseType().getName());
        String backupOverdueDay = systemSetting.getBackupOverdueDay();
        backupOverdueDay = StringUtils.isBlank(backupOverdueDay) ? "30" : backupOverdueDay;
        callerContext.setCallerId(SystemEntityCodes.ADMIN_USER_ID);
        backupDatabase();

        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.BackupDatabase,
                FilterHelper.toFilter(new Filter(FilterHelper.AND, new FilterItem("state","EQ","1"),new FilterItem("overdue","EQ","0")
                        ,new FilterItem("overdue","EQ",backupOverdueDay)))
                , null, null, new Pagination(1, 50), "backupFile", "backupDatabaseId");

        log.info("自动备份完成");
        if (CollUtil.isEmpty(entityRecords)) {
            return;
        }
        for (EntityRecord entityRecord : entityRecords) {
            List<UploadItem> backupFiles = entityRecord.getFieldValue("backupFile");
            for (UploadItem uploadItem : backupFiles) {
                String path = uploadItem.getUrl().substring("/file/get".length());
                File file = new File(uploadDir.getFileDir() + path);
                if (file.exists()) {
                    file.delete();
                }
            }
            entityRecord.setFieldValue("overdue", true);
            entityRecord.setFieldValue("backupFile", null);
            super.updateRecord(entityRecord);
        }
        log.info("清除过期备份完成");
    }


    public void backupDatabase() {
        if(DbHelper.getDataBaseType() == DatabaseTypeEnum.DM){
            dmDatabaseService.backupDatabase();
            return;
        }else if(DbHelper.getDataBaseType() == DatabaseTypeEnum.PG){
            pgDatabaseService.backupDatabase();
            return;
        }
        String database = null;
        boolean state = true;
        String errorLog = null;
        String backupSqlPath = null;
        try {
            //获取数据库连接信息
            String url = databaseConfig.getUrl();
            String[] connection = getConnectionByUrl(url);
            String host = connection[0];
            String port = connection[1];
            database = connection[2];
            String username = databaseConfig.getUsername();
            String password = databaseConfig.getPassword();

            //创建备份目录
            File directory = new File(Paths.get(uploadDir.getFileDir(), BACKUP_SQL_PATH).toString());
            if (!directory.exists()) {
                directory.mkdirs();
            }

            String dumpPath = getDumpPath();
            backupSqlPath = BACKUP_SQL_PATH + database  + "_" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_FORMAT) + ".sql";
            String sqlPath = Paths.get(uploadDir.getFileDir(), backupSqlPath).toString();

            String command = "%s -h %s -P %s -u %s -p%s mysql -B %s --default-character-set=utf8 --opt --extended-insert=true --hex-blob -R -x> %s";

            ProcessBuilder builder = new ProcessBuilder();
            OsInfo osInfo = SystemUtil.getOsInfo();
            if (osInfo.isWindows()) {
                command = String.format(command, dumpPath, host, port, username, password, database, sqlPath);
                builder.command("cmd.exe", "/c", command);
            } else if (osInfo.isLinux()) {
                command = String.format(command, dumpPath, host, port, username, password, database, sqlPath);
                builder.command("/bin/sh", "-c", command);
            } else if (osInfo.isMac()) {
                command = String.format("%s %s -h %s -P %s -u %s -p%s        --default-character-set=utf8        --extended-insert=true        --opt --hex-blob        -R        -x >%s"
                        , dumpPath, database, host, port, username, password, sqlPath);
                builder.command(command);
            }

            log.info("Backup Database command:{}", command);
            builder.redirectErrorStream(true);
            Process process = builder.start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.error("Backup failed :{}",exitCode);
                state = false;
            }
        } catch (Exception e) {
            state = false;
            try {
                // 获取异常完整的异常信息
                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);
                e.printStackTrace(pw);
                errorLog = sw.toString();
            } catch (Exception e2) {
                log.error("获取数据库备份异常信息失败", e2);
            }
            log.info("数据库备份异常", e);
        } finally {
            EntityRecord entityRecord = pm.newRecord(SystemEntities.BackupDatabase);
            entityRecord.setFieldValue("database", database);
            entityRecord.setFieldValue("state", state);
            entityRecord.setFieldValue("errorLog", errorLog);
            entityRecord.setFieldValue("overdue", false);
            if (state) {
                List<Map<String, String>> backupFile = new ArrayList<>();
                Map<String, String> uploadResult = new HashMap<>();
                uploadResult.put("name", database + "备份.sql");
                uploadResult.put("url", "/file/get/" + backupSqlPath);
                backupFile.add(uploadResult);
                entityRecord.setFieldValue("backupFile", JSON.toJSONString(backupFile));
            }
            super.saveOrUpdateRecord(null, entityRecord);
        }
        if (!state) {
            throw new ServiceException("数据库备份失败");
        }
    }

    private String getDumpPath(){
        String databaseDumpPath = systemSetting.getDatabaseDumpPath();
        if(StringUtils.isBlank(databaseDumpPath)){
            throw new ServiceException("请先去系统配置-通用配置中设置备份命令地址。");
        }
        OsInfo osInfo = SystemUtil.getOsInfo();
        // 如果操作系统是 Linux，设置目标文件的执行权限
        if (osInfo.isLinux()) {
            try {
                new ProcessBuilder().command("/bin/sh", "-c", "chmod 744 " + databaseDumpPath).redirectErrorStream(true).start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return databaseDumpPath;
    }

    private String[] getConnectionByUrl(String url) {
        int begIndex = url.indexOf(MYSQL_SCHEME) + MYSQL_SCHEME.length();
        return url.substring(begIndex, url.indexOf("?", begIndex)).split(":|/");
    }

}
