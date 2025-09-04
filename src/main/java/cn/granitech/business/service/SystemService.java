package cn.granitech.business.service;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.autoconfig.SystemConfig;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.JsonHelper;
import cn.granitech.util.ObjectHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.exception.LicenseException;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.license.LicenseInfo;
import cn.granitech.web.enumration.ProductTypeEnum;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.RegisterLicense;
import cn.granitech.web.pojo.application.ServiceInfo;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Author lg
 * @Date 2023/8/17 9:44
 * @Description: 系统service
 */
@Service
public class SystemService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    public static final String SYSTEM_SETTING_ID = "systemSettingId";
    public static final String SETTING_NAME = "settingName";
    public static final String SETTING_VALUE = "settingValue";
    public static final String DEFAULT_VALUE = "defaultValue";

    /**
     * 内置对象
     */
    public static class InternalObject {
        public static final String SMS = "sms";
        public static final String EMAIL = "email";
        public static final String CLOUD_STORAGE = "cloudStorage";
        public static final String DING_TALK = "dingTalk";
        public static final String WX_WORK = "wxWork";
        public static final String WECHAT_MINI_APP = "wechatMiniApp";
    }


    public static final String LICENSE_CODE_KEY = "licenseCode";
    //特殊属性值处理
    public static final String[] STATUS_VALUES = {"watermark", "trialVersionFlag","autoBackup","mobilePhoneLogin","mobileTableButtonIsShow","verificationCodeLogin","openJobPosition","singleLoginSwitch","sessionFingerprintCheck"};
    //授权部署字段
    public static final String[] LICENSE_VALUES = {"account", "secretKey", "licenseCode", "offlineSign"};

    //Key:name ,value:EntityRecord
    private final Map<String, EntityRecord> settingCache = new LinkedHashMap<>();

    @Resource
    SystemSetting systemSetting;

    @Resource
    ServiceInfo serviceInfo;

    @Resource
    SystemConfig systemConfig;

    public void updateSysSetting(SystemSetting systemSetting) {
        Map<String, Object> userUpdateMap = JsonHelper.writeObjectAsMap(systemSetting);
        updateInternalSetting(userUpdateMap, InternalObject.EMAIL, systemSetting.getEmailSetting());
        updateInternalSetting(userUpdateMap, InternalObject.SMS, systemSetting.getSmsSetting());
        updateInternalSetting(userUpdateMap, InternalObject.CLOUD_STORAGE, systemSetting.getCloudStorageSetting());
        updateInternalSetting(userUpdateMap, InternalObject.DING_TALK, systemSetting.getDingTalkSetting());
        updateInternalSetting(userUpdateMap, InternalObject.WX_WORK, systemSetting.getWxWorkSetting());
        updateInternalSetting(userUpdateMap, InternalObject.WECHAT_MINI_APP, systemSetting.getWechatMiniAppSetting());

        for (String key : userUpdateMap.keySet()) {
            EntityRecord entityRecord = settingCache.get(key);
            //有些key是对象属性名
            if (entityRecord == null) {
                continue;
            }
            entityRecord.setFieldValue(SETTING_VALUE, userUpdateMap.get(key).toString());
            updateRecord(entityRecord);
        }
        loadSystemSetting();
    }

    /**
     * 更新内置对象信息
     */
    private void updateInternalSetting(Map<String, Object> userUpdateMap, String key, Object setting) {
        if (setting != null) {
            userUpdateMap.put(key, JsonHelper.writeObjectAsString(setting));
        }
    }

    /**
     * 加载系统配置缓存
     */
    public void loadSystemSetting() {
        settingCache.clear();
        systemSetting.cleanObjectInfo();
        List<EntityRecord> settingList = queryListRecord(SystemEntities.SystemSetting, null, null, null, null, SYSTEM_SETTING_ID, SETTING_NAME, SETTING_VALUE, DEFAULT_VALUE);
        Map<String, Object> settingMap = new HashMap<>();
        for (EntityRecord entityRecord : settingList) {
            String name = entityRecord.getFieldValue(SETTING_NAME);
            String setValue = entityRecord.getFieldValue(SETTING_VALUE);
            if (Arrays.asList(STATUS_VALUES).contains(name)) {
                settingMap.put(name, Boolean.parseBoolean(setValue));
            } else {
                settingMap.put(name, setValue);
            }
            settingCache.put(name, entityRecord);
        }
        ObjectHelper.mapToObj(settingMap, systemSetting);

        cleanLowProductInfo();
    }

    /**
     * 获取SystemSetting
     */
    public SystemSetting getSystemSetting() {
        return systemSetting;
    }

    /**
     * 冲洗低版本不支持功能数据
     */
    private void cleanLowProductInfo() {
        LicenseInfo licenseInfo = systemSetting.getLicenseInfo();
        if (licenseInfo == null) {
            return;
        }
        //放开免费版对钉钉和企业微信的限制
//        ProductTypeEnum productTypeEnum = ProductTypeEnum.getTypeByName(licenseInfo.getProductType());
//        productTypeEnum.cleanLowProductInfo(systemSetting);
    }

    /**
     * 注册授权信息
     *
     * @return
     */
    @SystemRight(SystemRightEnum.ADMIN_ROLE)
    public LicenseInfo registerLicense(RegisterLicense registerLicense) {
        String account = StrUtil.trim(registerLicense.getAccount());
        String secretKey = StrUtil.trim(registerLicense.getSecretKey());
        String licenseCode = StrUtil.trim(registerLicense.getLicenseCode());
        String offlineSign = StrUtil.trim(registerLicense.getOfflineSign());

        LicenseInfo licenseInfo;
        try {
            licenseInfo = pm.validateLicense(systemSetting.getAppName(), account, secretKey, licenseCode, serviceInfo.getPort(), offlineSign);
            if(licenseInfo.getProductType().equals("免费版")){
                //免费版视为授权失败
                throw new ServiceException("授权失败！");
            }
            systemSetting.setLicenseInfo(licenseInfo);
        } catch (Exception e) {
            throw new ServiceException(e.getMessage());
        }
        SystemSetting systemSetting = new SystemSetting();
        //离线授权
        if (StrUtil.isNotBlank(registerLicense.getOfflineSign())) {
            systemSetting.setOfflineSign(offlineSign);
        } else {
            systemSetting.setAccount(account);
            systemSetting.setSecretKey(secretKey);
            systemSetting.setLicenseCode(licenseCode);
            systemSetting.setOfflineSign(null);
        }
        //授权部署
        if (!settingCache.containsKey(LICENSE_CODE_KEY)) {
            for (String licenseValue : LICENSE_VALUES) {
                EntityRecord entityRecord = newRecord(SystemEntityCodes.SYSTEM_SETTING_CODE);
                entityRecord.setFieldValue(SETTING_NAME, licenseValue);
                createRecord(entityRecord);
                settingCache.put(licenseValue, entityRecord);
            }
        }
        updateSysSetting(systemSetting);
        return licenseInfo;
    }

    /**
     * 获取授权信息
     *
     * @return
     */
    public LicenseInfo getLicenseInfo() {
        return pm.getLicenseInfo();
    }

    /**
     * 授权方法
     */
    public LicenseInfo license() {
        //获取数据库中的授权信息
        String account = systemSetting.getAccount();
        String secretKey = systemSetting.getSecretKey();
        String licenseCode = systemSetting.getLicenseCode();
        //如果配置文件中配置了授权信息，优先使用配置文件。
        if(StrUtil.isNotBlank(systemConfig.getAccount()) && StrUtil.isNotBlank(systemConfig.getSecretKey())
                && StrUtil.isNotBlank(systemConfig.getLicenseCode())){
             account = systemConfig.getAccount().trim();
             secretKey = systemConfig.getSecretKey().trim();
             licenseCode = systemConfig.getLicenseCode().trim();
            log.info("加载配置文件授权信息。");
        }
        log.info("【Account：{},SecretKey：{},LicenseCode：{},Port：{},OfflineSign:{}】", account, secretKey, licenseCode, serviceInfo.getPort(), systemSetting.getOfflineSign());
        LicenseInfo licenseInfo = pm.validateLicense(systemSetting.getAppName(), account, secretKey, licenseCode, serviceInfo.getPort(), systemSetting.getOfflineSign());
        log.info("设备信息:\n{}", licenseInfo.getLicenseDetail());
        systemSetting.setLicenseInfo(licenseInfo);
        cleanLowProductInfo();
        return licenseInfo;
    }

}
