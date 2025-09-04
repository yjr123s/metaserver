package cn.granitech.business.service;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.ZipHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.pojo.ExportEntityBody;
import cn.granitech.web.pojo.exportData.ExportEntityData;
import cn.granitech.web.pojo.exportData.ExportOtherData;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.fasterxml.jackson.core.JsonProcessingException;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.EncryptionMethod;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AppService extends BaseService {


    private final Logger log = LoggerFactory.getLogger(getClass());

    /**
     * 导出应用压缩包文件名称: 应用数据文件
     */
    private static final String ZIP_FILE_APP_MANAGEMENT_NAME = "appManagement";
    /**
     * 导出应用压缩包文件名称: 实体相关数据文件
     */
    private static final String ZIP_FILE_ENTITY_DATA_NAME = "entityData";
    /**
     * 导出应用压缩包文件名称: 导航相关数据文件
     */
    private static final String ZIP_FILE_OTHER_DATA_NAME = "otherData";

    private static final String ZIP_FILE_SUFFIX = ".json";



    @Resource
    EntityManagerService entityManagerService;


    /**
     * 保存应用
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    @Transactional
    public EntityRecord saveApp(String recordId, Map<String, Object> dataMap) {
        ID recordID = null;
        if (StrUtil.isBlank(recordId)) {
            String appAbbr = (String) dataMap.get("appAbbr");
            if (StrUtil.isBlank(appAbbr)) {
                throw new ServiceException("请填写应用唯一简称!");
            }
            //检测唯一名称
            if (queryAppByAbbr(appAbbr) != null) {
                throw new ServiceException("应用唯一简称已存在,请修改!");
            }
            Integer startingCode = (Integer) dataMap.get("startingCode");
            if (startingCode == null || startingCode < 100000) {
                throw new ServiceException("起始编码必须大于100000,请修改!");
            }
            //判断应用编码范围是否可用
            Integer entityNumber = (Integer) dataMap.get("entityNumber");
            checkEntityNumber(startingCode,entityNumber);
            dataMap.put("isInstalled", false);
        } else {
            recordID = ID.valueOf(recordId);
            //修改时不允许变更版本号
            dataMap.remove("appAbbr");
            dataMap.remove("startingCode");
            dataMap.remove("isInstalled");
            //修改实体数量时需检测应用编码范围是否可用
            if(dataMap.containsKey("entityNumber")){
                EntityRecord app = super.queryRecordById(recordID);
                int appStartCode = app.getFieldValue("startingCode");
                int appEntityNumber = app.getFieldValue("entityNumber");
                Integer entityNumber = (Integer) dataMap.get("entityNumber");
                if(appEntityNumber != entityNumber){
                    //判断应用编码范围是否可用
                    checkEntityNumber(appStartCode, entityNumber);
                }
            }
        }
        //保存数据
        EntityRecord record = super.newRecord(SystemEntities.AppManagement);
        EntityHelper.formatFieldValue(record, dataMap);
        super.saveOrUpdateRecord(recordID, record);
        return record;
    }

    private void checkEntityNumber(int startingCode, int entityNumber) {
        int endCode = startingCode + entityNumber - 1;
        List<EntityRecord> appList = super.queryListRecord(SystemEntities.AppManagement, " isInstalled = 0 ", null, null, null);
        appList.forEach(app -> {
            int appStartCode = app.getFieldValue("startingCode");
            int appEntityNumber = app.getFieldValue("entityNumber");
            int appEndCode = appStartCode + appEntityNumber - 1;
            if((startingCode <= appEndCode && startingCode >= appStartCode)
                    || (endCode <= appEndCode && endCode >= appStartCode)){
                String appName = app.getFieldValue("appName");
                throw new ServiceException("应用编码范围与其他应用冲突(%s),请修改!",appName);
            }
        });
        //判断应用编码与现有实体是否冲突
        pm.getMetadataManager().getEntitySet().forEach(entity -> {
            if(entity.getEntityCode() >= startingCode && entity.getEntityCode() <= endCode){
                throw new ServiceException("应用编码范围内已存在实体(%s),请修改!",entity.getLabel());
            }
        });
    }

    /**
     * 删除应用
     *
     * @param recordId
     */
    @Transactional
    public void deleteApp(String recordId) {
        EntityRecord record = super.queryRecordById(ID.valueOf(recordId));
        boolean isInstalled = record.getFieldValue("isInstalled");
        if (isInstalled) {
            throw new ServiceException("安装的应用无法删除!");
        }
        String appAbbr = record.getFieldValue("appAbbr");
        Collection<Entity> appEntitySet = pm.getMetadataManager().getAppEntitySet(appAbbr);
        super.deleteRecord(ID.valueOf(recordId));

        appEntitySet.forEach(entity -> {
            try {
                entityManagerService.deleteEntity(entity.getName());
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        });

    }


    /**
     * 根据应用简称获取应用
     *
     * @param appAbbr 应用简称
     * @return
     */
    public EntityRecord queryAppByAbbr(String appAbbr) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("appAbbr", appAbbr);
        return super.queryOneRecord(SystemEntities.AppManagement, " appAbbr = :appAbbr ", paramMap, null);
    }

    /**
     * 导出应用
     *
     * @param appAbbr  应用简称
     * @param password 导出文件密码
     * @return
     * @throws IOException
     */
    @Transactional
    public ZipFile exportApp(String appAbbr, String password) throws IOException {
        EntityRecord record = this.queryAppByAbbr(appAbbr);
        if (record == null) {
            throw new ServiceException("导出应用不存在!");
        }
        Collection<Entity> appEntitySet = pm.getMetadataManager().getAppEntitySet(appAbbr);
        if (appEntitySet == null || appEntitySet.isEmpty()) {
            throw new ServiceException("当前应用未包含实体,请先设计应用!");
        }
        //生成应用信息文件
        File appManagementFile = ZipHelper.convertStringToFile(JSON.toJSONString(record.getValuesMap()), ZIP_FILE_APP_MANAGEMENT_NAME,ZIP_FILE_SUFFIX);
        //生成实体导出文件(实体-字段-表单设计-列表设计-审批配置-触发器-仪表盘-报表设计-外部表单)
        ExportEntityBody exportEntityBody = new ExportEntityBody(appEntitySet.stream().map(Entity::getName).collect(Collectors.toList()), true, true, true, true, true, true, true);
        ExportEntityData exportEntityData = entityManagerService.quertExportEntityData(exportEntityBody);
        File entityDataFile = ZipHelper.convertStringToFile(JSON.toJSONString(exportEntityData), ZIP_FILE_ENTITY_DATA_NAME,ZIP_FILE_SUFFIX);
        //生成其他导出数据文件
        List<EntityRecord> navigationList = super.queryListRecord(SystemEntities.LayoutConfig, String.format(" applyType = 'NAV' AND appAbbr = '%s' ", appAbbr), null, null, null);
        List<EntityRecord> chartList = super.queryListRecord(SystemEntities.Chart, String.format(" appAbbr = '%s' ", appAbbr), null, null, null);
        ExportOtherData exportOtherData = new ExportOtherData();
        if(navigationList != null){
            exportOtherData.setNavigationList(navigationList.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList()));
        }
        if(chartList != null){
            exportOtherData.setChartList(chartList.stream().map(EntityRecord::getValuesMap).collect(Collectors.toList()));
        }
        File navigationData = ZipHelper.convertStringToFile(JSON.toJSONString(exportOtherData), ZIP_FILE_OTHER_DATA_NAME,ZIP_FILE_SUFFIX);

        return ZipHelper.createZipFile(password, appManagementFile, entityDataFile, navigationData);
    }

    /**
     * 安装应用
     *
     * @param inputStream 文件流
     * @param password    密码
     */
    @Transactional
    public List<String> installApp(InputStream inputStream, String password) {
        try {
            File tempFile = ZipHelper.convertInputStreamToFile(inputStream, "temp.zip");
            // 使用ZipFile类读取临时文件
            ZipFile zipFile = new ZipFile(tempFile);
            if (zipFile.isEncrypted()) {
                if (StrUtil.isBlank(password)) {
                    throw new ServiceException("当前安装的应用包为加密安装,请输入密码");
                }
                ZipParameters parameters = new ZipParameters();
                zipFile.setPassword(password.toCharArray());
                parameters.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD); // 或 EncryptionMethod.AES
            }

            StringBuffer appManagementJson = ZipHelper.getFileTextByZip(zipFile, ZIP_FILE_APP_MANAGEMENT_NAME);
            StringBuffer entityDataJson = ZipHelper.getFileTextByZip(zipFile, ZIP_FILE_ENTITY_DATA_NAME);
            StringBuffer otherDataJson = ZipHelper.getFileTextByZip(zipFile, ZIP_FILE_OTHER_DATA_NAME);
            if (appManagementJson == null || entityDataJson == null) {
                throw new ServiceException("非法的应用包!");
            }
            Map<String, Object> appManagementMap = JSON.parseObject(String.valueOf(appManagementJson), JSONReader.Feature.SupportClassForName);
            ExportEntityData exportEntityData = JSON.parseObject(String.valueOf(entityDataJson), ExportEntityData.class, JSONReader.Feature.SupportClassForName);
            if (appManagementMap == null || exportEntityData == null) {
                throw new ServiceException("非法的应用包!");
            }
            //检测应用是否可以安装
            String appAbbr = (String) appManagementMap.get("appAbbr");
            EntityRecord record = queryAppByAbbr(appAbbr);
            if (record != null) {
                throw new ServiceException("已存在同名应用,无法再次安装!");
            }
            if (pm.getLicenseInfo().getEntityLimit() == null
                    || (pm.getLicenseInfo().getEntityLimit() - EntityHelper.getCustomEntityList().size()) < exportEntityData.getEntityList().size()) {
                throw new ServiceException("当前版本剩余可用实体数量不足,无法安装!");
            }

            //导入应用相关数据
            List<String> errorLog = entityManagerService.importEntityData(exportEntityData);
            if (!errorLog.isEmpty()) {
                return errorLog;
            }

            record = pm.newRecord(SystemEntities.AppManagement);
            EntityHelper.formatFieldValue(record, appManagementMap);
            record.setFieldValue("isInstalled", true);
            pm.importRecord(record);

            ExportOtherData exportOtherData = JSON.parseObject(String.valueOf(otherDataJson), ExportOtherData.class, JSONReader.Feature.SupportClassForName);
            if(!exportOtherData.getChartList().isEmpty()){
                exportOtherData.getChartList().forEach(chartMap -> {
                    EntityRecord chart = pm.newRecord(SystemEntities.Chart);
                    EntityHelper.formatFieldValue(chart, chartMap);
                    chart.setFieldValue("appAbbr", null);
                    pm.importRecord(chart);
                });
            }
            if(!exportOtherData.getNavigationList().isEmpty()){
                exportOtherData.getNavigationList().forEach(navigationMap -> {
                    EntityRecord navigation = pm.newRecord(SystemEntities.LayoutConfig);
                    EntityHelper.formatFieldValue(navigation, navigationMap);
                    navigation.setFieldValue("appAbbr", null);
                    pm.importRecord(navigation);
                });
            }



        } catch (ZipException e) {
            throw new ServiceException("安装密码错误!");
        } catch (IOException e) {
            log.error("安装包读取异常!", e);
            throw new ServiceException("安装包读取异常!");
        }
        return null;
    }

}
