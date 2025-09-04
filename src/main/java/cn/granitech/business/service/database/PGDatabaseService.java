package cn.granitech.business.service.database;

import cn.granitech.autoconfig.DatabaseConfig;
import cn.granitech.business.service.BaseService;
import cn.granitech.exception.ServiceException;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.UploadDir;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.system.OsInfo;
import cn.hutool.system.SystemUtil;
import com.alibaba.fastjson2.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

/**
 * @Author lg
 * @Date 2023/12/8 11:22
 * @Description: 数据库操作
 */
@Service
public class PGDatabaseService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());


    private final String SCHEME = "postgresql://";

    private final String BACKUP_SQL_PATH = "/backup/";

    @Resource
    DatabaseConfig databaseConfig;

    @Resource
    UploadDir uploadDir;
    @Resource
    SystemSetting systemSetting;


    public void backupDatabase() {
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

            String command = "export PGPASSWORD='%s';%s -U %s -h %s -p %s -d %s -f %s";

            ProcessBuilder builder = new ProcessBuilder();

            OsInfo osInfo = SystemUtil.getOsInfo();
            if (osInfo.isWindows()) {
                command = String.format(command,password, dumpPath, username, host, port, database, sqlPath);
                builder.command("cmd.exe", "/c", command);
            } else if (osInfo.isLinux()) {
                command = String.format(command,password,dumpPath, username, host, port, database, sqlPath);
                builder.command("/bin/sh", "-c", command);
            }else{
                throw new ServiceException("当前操作系统(%s)不支持自动备份！", osInfo.getName());
            }

            log.info("Backup Database command:{}", command);
            builder.redirectErrorStream(true);
            Process process = builder.start();
            processSubprocessBuffer(process);
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.info("Backup failed :{}",exitCode);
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

    /**
     * 处理标准输出和标准错误，不然缓冲区满了会阻塞程序!!!
     */
    private void processSubprocessBuffer(Process process) {
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.info("SPARK STDOUT: " + new String(line.getBytes("GBK"), StandardCharsets.UTF_8));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();

        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.info("SPARK STDERR: " + line);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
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
        int begIndex = url.indexOf(SCHEME) + SCHEME.length();
        int endIndex = url.indexOf("?", begIndex);
        endIndex = endIndex == -1 ? url.length() : endIndex;
        return url.substring(begIndex, endIndex).split(":|/");
    }

}
