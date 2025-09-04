package cn.granitech.business.service;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.DbHelper;
import cn.granitech.util.EntityHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.cache.QueryCache;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.pojo.ExportUpgradeSqlBody;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.UploadDir;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.io.UpgradeForeword;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.*;

@Service
public class DevVersionHistoryService extends BaseService {

    /**
     * 导出sql时必定导出的类型
     * |MetaEntity|元数据实体|
     * |MetaField|元数据字段|
     * |TableDDL|物理表DDL|
     * |ColumnDDL|物理字段DDL|
     * |ReferenceList|多对多引用数据更新|
     */
    private final List<String> SYSTEM_TYPE_LIST = Arrays.asList("MetaEntity","MetaField","TableDDL","ColumnDDL","ReferenceList");

    @Resource
    SystemSetting systemSetting;
    @Resource
    DataSource dataSource;
    @Resource
    PersistenceManager pm;
    @Resource
    UserService userService;
    @Resource
    RoleService roleService;


    /**
     * 新增修改版本管理
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    @Transactional
    public EntityRecord saveDevVersionHistory(String recordId, Map<String, Object> dataMap) {
        ID recordID = null;
        //新增时自动递增版本号
        if (StrUtil.isBlank(recordId)) {
            EntityRecord lastRecord = super.queryOneRecord(SystemEntities.DevVersionHistory, null, null, " createdOn DESC ");
            int version = 0;
            if (lastRecord != null) {
                version = lastRecord.getFieldValue("version");
            }
            dataMap.put("version", version + 1);
        } else {
            recordID = ID.valueOf(recordId);
            //修改时不允许变更版本号
            dataMap.remove("version");
        }
        //保存数据
        EntityRecord record = super.newRecord(SystemEntities.DevVersionHistory);
        EntityHelper.formatFieldValue(record, dataMap);
        super.saveOrUpdateRecord(recordID, record);
        return record;
    }


    /**
     * 删除版本管理
     *
     * @param recordId 记录id
     */
    @Transactional
    public void deleteRecord(String recordId) {
        super.deleteRecord(ID.valueOf(recordId));
    }


    public StringBuffer exportUpgradeSql(ExportUpgradeSqlBody exportUpgradeSqlBody) {
        int beginVersion = exportUpgradeSqlBody.getBeginVersion();
        int endVersion = exportUpgradeSqlBody.getEndVersion();

        String filter = " version = %s";
        EntityRecord beginRecord = super.queryOneRecord(SystemEntities.DevVersionHistory, String.format(filter, beginVersion), null, null);
        if (beginRecord == null) {
            throw new ServiceException("开始版本号无效！");
        }
        EntityRecord endRecord = super.queryOneRecord(SystemEntities.DevVersionHistory, String.format(filter, endVersion), null, null);
        if (endRecord == null) {
            throw new ServiceException("结束版本号无效！");
        }
        Date begin = beginRecord.getFieldValue("createdOn");
        Date end = endRecord.getFieldValue("createdOn");
        //获取更新脚本
        StringBuffer sql = queryDevelopSql(begin,end,exportUpgradeSqlBody.getExportTypeList());
        //获取更新脚本前言
        UpgradeForeword upgradeForeword = new UpgradeForeword(beginVersion, endVersion, DbHelper.getDataBaseType().getName());
        return upgradeForeword.getForewordText().append(sql);
    }

    /**
     * 查询指定时间内的更新sql
     *
     * @return
     */
    public StringBuffer queryDevelopSql(Date begin,Date end,List<String> exportTypeList) {
        exportTypeList.addAll(SYSTEM_TYPE_LIST);
        StringBuffer devSqlHistory = new StringBuffer();
        String filter = String.format(" createdOn >= :begin AND createdOn <= :end AND sqlType IN ('%s') ",String.join("','",exportTypeList));
        Map<String,Object> paramMap = new HashMap<>();
        paramMap.put("begin",begin);
        paramMap.put("end",end);
        List<EntityRecord> devSqlHistoryList = super.queryListRecord(SystemEntities.DevSqlHistory,filter, paramMap, "autoId ASC", null);
        for (EntityRecord record : devSqlHistoryList) {
            devSqlHistory.append((String) record.getFieldValue("sqlText")).append("\n\n");
        }
        return devSqlHistory;
    }


    @Transactional
    public int upgradeDevelopSql(InputStream inputStream) throws IOException {
        List<String> scriptList = IOUtils.readLines(inputStream, "utf-8");

        UpgradeForeword upgradeForeword = new UpgradeForeword(scriptList);
        checkUpgradeForeword(upgradeForeword);

        //整理sql脚本
        List<String> sqlList = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        for (int i = upgradeForeword.getForewordEndIndex(); i < scriptList.size(); i++) {
            String script = scriptList.get(i);
            if (StringUtils.isBlank(script)) {
                if (sql.length() > 0) {
                    sqlList.add(sql.toString());
                    sql = new StringBuilder();
                }
                continue;
            }
            sql.append(script).append("\n");
        }

        //按顺序执行脚本
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        for (String sqlText : sqlList) {
            jdbcTemplate.execute(sqlText);
        }

        //更新开发版本号
        EntityRecord setting = super.queryOneRecord(SystemEntities.SystemSetting, " settingName = 'developSqlVersion' ", null, null);
        setting.setFieldValue("settingValue", String.valueOf(upgradeForeword.getEndVersion()));
        super.updateRecord(setting);
        systemSetting.setDevelopSqlVersion(String.valueOf(upgradeForeword.getEndVersion()));

        //清理名称缓存
        QueryCache queryCache = pm.getQueryCache();
        queryCache.deleteIDByEntity(SystemEntities.User);
        queryCache.deleteIDByEntity(SystemEntities.Department);
        queryCache.deleteIDByEntity(SystemEntities.Role);

        //重新加载多引用缓存
        queryCache.updateIDNameList(SystemEntities.User);

        //重新加载实体缓存
        pm.getMetadataManager().reloadCache(dataSource);

        //重新加载字典选项
        pm.getQueryCache().getOptionCacheManager().loadAllOptions();
        pm.getQueryCache().getOptionCacheManager().loadAllStatuses();
        pm.getQueryCache().getTagCacheManager().loadAllTags();

        //重新加载用户部门缓存
        userService.reloadCache();

        //重新加载角色缓存
        roleService.loadRoleCache();

        return upgradeForeword.getEndVersion();
    }

    private void checkUpgradeForeword(UpgradeForeword upgradeForeword) {
        if (upgradeForeword.getBeginVersion() == 0 || upgradeForeword.getEndVersion() == 0 || upgradeForeword.getDatabaseType() == null) {
            throw new ServiceException("更新脚本格式不正确！");
        }
        int devSqlHistoryVersion = Integer.parseInt(systemSetting.getDevelopSqlVersion());
        if (upgradeForeword.getBeginVersion() != devSqlHistoryVersion) {
            throw new ServiceException("开始版本号与当前数据库开发版本号不一致！");
        }
        if (upgradeForeword.getEndVersion() <= devSqlHistoryVersion) {
            throw new ServiceException("结束版本号必须大于当前数据库开发版本号！");
        }
        if (!upgradeForeword.getDatabaseType().equals(DbHelper.getDataBaseType().getName())) {
            throw new ServiceException("脚本类型与当前数据库类型不一致！");
        }
    }
}
