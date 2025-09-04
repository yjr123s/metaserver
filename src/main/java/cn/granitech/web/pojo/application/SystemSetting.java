package cn.granitech.web.pojo.application;

import cn.granitech.util.JsonHelper;
import cn.granitech.variantorm.persistence.license.LicenseInfo;
import com.alibaba.fastjson2.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Author lg
 * @Date 2023/8/17 11:13
 * @Description: 系统配置
 * 字段类型不要使用java基本类型
 */
@Component
public class SystemSetting {

    /**
     * 系統版本
     */
    private final String version = "1.8.0427";

    /**
     * 版本
     */
    private String dbVersion;
    /**
     * 试用版本标志
     */
    private Boolean trialVersionFlag;

    /**
     * 运行模式
     * prod: 生产模式，会隐藏授权许可
     * dev: 开发模式
     *
     */
    private String appMode;

    /**
     * 项目名称
     */
    private String appName;
    /**
     * 项目地址
     */
    private String homeURL;

    /**
     * 页脚
     */
    private String pageFooter;
    /**
     * 图标logo
     */
    private String logo;
    /**
     * 黑白
     */
    private String logoWhite;
    /**
     * 主题颜色
     */
    private String themeColor;
    /**
     * 水印
     */
    private Boolean watermark;
    /**
     * 标题
     */
    private String appTitle;
    /**
     * 子标题
     */
    private String appSubtitle;
    /**
     * pc登录页面展示图
     */
    private String pcLoginPicture;
    /**
     * mobile登录页面展示图
     */
    private String mobileLoginPicture;
    /**
     * 描述
     */
    private String appIntro;
    /**
     * 短信
     */
    private SMSSetting smsSetting;
    /**
     * 邮件
     */
    private EmailSetting emailSetting;
    /**
     * 微信小程序配置
     */
    private WechatMiniAppSetting wechatMiniAppSetting;
    /**
     * 云储存
     */
    @Autowired
    private CloudStorageSetting cloudStorageSetting;
    /**
     * 钉钉配置
     */
    private DingTalkSetting dingTalkSetting;
    /**
     * 企业微信配置
     */
    private WxWorkSetting wxWorkSetting;
    /**
     * 账号
     */
    private String account;
    /**
     * 秘钥
     */
    private String secretKey;
    /**
     * 授权码
     */
    private String licenseCode;
    /**
     * 离线授权码
     */
    private String offlineSign;
    /**
     * 授权信息
     */
    private LicenseInfo licenseInfo;
    /**
     * 待办任务提醒时间表达式
     */
    private String todoTaskCorn;

    /**
     * 是否开启自动备份
     */
    private Boolean autoBackup;
    /**
     * 备份失效时间
     */
    private String backupOverdueDay;
    /**
     * 备份周期（几天备份一次）
     */
    private String backupCycle;

    private String dateFormat;

    private String dateTimeFormat;

    private String sms;

    private String email;

    /**
     * 微信小程序配置
     */
    private String wechatMiniApp;

    /**
     * 云存储
     */
    private String cloudStorage;
    /**
     * 钉钉
     */
    private String dingTalk;

    /**
     * 企业微信
     */
    private String wxWork;

    /**
     * sql版本号
     */
    private String sqlVersion;

    /**
     * 审核完成可修改的实体名称。用，分隔
     */
    private String approvalModifiableEntity;


    /**
     * 是否开启手机号登录
     */
    private Boolean mobilePhoneLogin;


    /**
     * 账密登录是否需要输入验证码
     */
    private Boolean verificationCodeLogin;


    /**
     * 移动端列表展示样式(列表/卡片)
     */
    private String mobileTableStyleType;


    /**
     * 工作台图标展示样式(圆角/方块)
     */
    private String mobileStagingStyleType;


    /**
     * 工作台图标底色
     */
    private String mobileStagingIconBgc;


    /**
     * 移动端列表操作按钮是否展示
     */
    private Boolean mobileTableButtonIsShow;


    /**
     * 数据库备份命令地址
     */
    private String databaseDumpPath;

    /**
     * 开发sql版本号
     * 非系统版本好，用于版本管理
     */
    private String developSqlVersion;

    /**
     * 布局配置
     */
    private String layoutConfig;

    /**
     * 详情页table位置
     */
    private String detailTabsPosition;

    /**
     * 文件预览地址
     */
    private String fileOnlinePreviewPath;
    /**
     * 是否开启岗位模块
     */
    private Boolean openJobPosition;
    /**
     * 单点登录开关
     */
    private Boolean singleLoginSwitch;
    /**
     * 会话指纹验证
     */
    private Boolean sessionFingerprintCheck;



    public void cleanObjectInfo() {
        smsSetting = null;
        emailSetting = null;
        //cloudStorageSetting = null;
        dingTalkSetting = null;
        wxWorkSetting = null;
        wechatMiniAppSetting = null;
    }

    public String getDetailTabsPosition() {
        return detailTabsPosition;
    }

    public void setDetailTabsPosition(String detailTabsPosition) {
        this.detailTabsPosition = detailTabsPosition;
    }

    public Boolean getSessionFingerprintCheck() {
        return sessionFingerprintCheck;
    }

    public void setSessionFingerprintCheck(Boolean sessionFingerprintCheck) {
        this.sessionFingerprintCheck = sessionFingerprintCheck;
    }

    public Boolean getSingleLoginSwitch() {
        return singleLoginSwitch;
    }

    public void setSingleLoginSwitch(Boolean singleLoginSwitch) {
        this.singleLoginSwitch = singleLoginSwitch;
    }

    public Boolean getOpenJobPosition() {
        return openJobPosition;
    }

    public void setOpenJobPosition(Boolean openJobPosition) {
        this.openJobPosition = openJobPosition;
    }


    public String getPcLoginPicture() {
        return pcLoginPicture;
    }

    public void setPcLoginPicture(String pcLoginPicture) {
        this.pcLoginPicture = pcLoginPicture;
    }

    public String getMobileLoginPicture() {
        return mobileLoginPicture;
    }

    public void setMobileLoginPicture(String mobileLoginPicture) {
        this.mobileLoginPicture = mobileLoginPicture;
    }

    public String getFileOnlinePreviewPath() {
        return fileOnlinePreviewPath;
    }

    public void setFileOnlinePreviewPath(String fileOnlinePreviewPath) {
        this.fileOnlinePreviewPath = fileOnlinePreviewPath;
    }

    public String getDevelopSqlVersion() {
        return developSqlVersion;
    }

    public void setDevelopSqlVersion(String developSqlVersion) {
        this.developSqlVersion = developSqlVersion;
    }

    public String getDatabaseDumpPath() {
        return databaseDumpPath;
    }

    public void setDatabaseDumpPath(String databaseDumpPath) {
        this.databaseDumpPath = databaseDumpPath;
    }

    public Boolean getVerificationCodeLogin() {
        return verificationCodeLogin;
    }

    public void setVerificationCodeLogin(Boolean verificationCodeLogin) {
        this.verificationCodeLogin = verificationCodeLogin;
    }

    public String getLayoutConfig() {
        return layoutConfig;
    }

    public void setLayoutConfig(String layoutConfig) {
        this.layoutConfig = layoutConfig;
    }

    public String getMobileStagingIconBgc() {
        return mobileStagingIconBgc;
    }

    public void setMobileStagingIconBgc(String mobileStagingIconBgc) {
        this.mobileStagingIconBgc = mobileStagingIconBgc;
    }

    public void setMobileTableStyleType(String mobileTableStyleType) {
        this.mobileTableStyleType = mobileTableStyleType;
    }

    public String getMobileStagingStyleType() {
        return mobileStagingStyleType;
    }

    public void setMobileStagingStyleType(String mobileStagingStyleType) {
        this.mobileStagingStyleType = mobileStagingStyleType;
    }

    public void setMobileTableButtonIsShow(Boolean mobileTableButtonIsShow) {
        this.mobileTableButtonIsShow = mobileTableButtonIsShow;
    }

    public String getMobileTableStyleType() {
        return mobileTableStyleType;
    }

    public Boolean getMobileTableButtonIsShow() {
        return mobileTableButtonIsShow;
    }

    public String getApprovalModifiableEntity() {
        return approvalModifiableEntity;
    }

    public void setApprovalModifiableEntity(String approvalModifiableEntity) {
        this.approvalModifiableEntity = approvalModifiableEntity;
    }

    public Boolean getMobilePhoneLogin() {
        return mobilePhoneLogin != null && mobilePhoneLogin;
    }

    public void setMobilePhoneLogin(Boolean mobilePhoneLogin) {
        this.mobilePhoneLogin = mobilePhoneLogin;
    }

    public String getBackupCycle() {
        return backupCycle;
    }

    public void setBackupCycle(String backupCycle) {
        this.backupCycle = backupCycle;
    }

    public String getHomeURL() {
        return homeURL;
    }

    public void setHomeURL(String homeURL) {
        this.homeURL = homeURL;
    }

    public Boolean getAutoBackup() {
        return autoBackup == null ? false : autoBackup;
    }

    public void setAutoBackup(Boolean autoBackup) {
        this.autoBackup = autoBackup;
    }

    public String getBackupOverdueDay() {
        return backupOverdueDay;
    }

    public void setBackupOverdueDay(String backupOverdueDay) {
        this.backupOverdueDay = backupOverdueDay;
    }

    public String getVersion() {
        return version;
    }

    public String getCloudStorage() {
        return cloudStorage;
    }

    public void setCloudStorage(String cloudStorage) {
        this.cloudStorage = cloudStorage;
    }

    public String getDingTalk() {
        return dingTalk;
    }

    public void setDingTalk(String dingTalk) {
        this.dingTalk = dingTalk;
    }

    public String getWxWork() {
        return wxWork;
    }

    public void setWxWork(String wxWork) {
        this.wxWork = wxWork;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getLicenseCode() {
        return licenseCode;
    }

    public void setLicenseCode(String licenseCode) {
        this.licenseCode = licenseCode;
    }

    public String getSqlVersion() {
        return sqlVersion;
    }

    public void setSqlVersion(String sqlVersion) {
        this.sqlVersion = sqlVersion;
    }

    public String getAppTitle() {
        return appTitle;
    }

    public void setAppTitle(String appTitle) {
        this.appTitle = appTitle;
    }

    public String getAppSubtitle() {
        return appSubtitle;
    }

    public void setAppSubtitle(String appSubtitle) {
        this.appSubtitle = appSubtitle;
    }

    public String getAppIntro() {
        return appIntro;
    }

    public void setAppIntro(String appIntro) {
        this.appIntro = appIntro;
    }

    public Boolean getWatermark() {
        return watermark;
    }

    public void setWatermark(Boolean watermark) {
        this.watermark = watermark;
    }

    public String getThemeColor() {
        return themeColor;
    }

    public void setThemeColor(String themeColor) {
        this.themeColor = themeColor;
    }

    public String getDbVersion() {
        return dbVersion;
    }

    public void setDbVersion(String dbVersion) {
        this.dbVersion = dbVersion;
    }

    public String getDateFormat() {
        return dateFormat;
    }

    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public String getDateTimeFormat() {
        return dateTimeFormat;
    }

    public void setDateTimeFormat(String dateTimeFormat) {
        this.dateTimeFormat = dateTimeFormat;
    }

    public String getSms() {
        return sms;
    }

    public void setSms(String sms) {
        this.sms = sms;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getPageFooter() {
        return pageFooter;
    }

    public void setPageFooter(String pageFooter) {
        this.pageFooter = pageFooter;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getLogoWhite() {
        return logoWhite;
    }

    public void setLogoWhite(String logoWhite) {
        this.logoWhite = logoWhite;
    }

    public Boolean getTrialVersionFlag() {
        return trialVersionFlag == null ? false : trialVersionFlag;
    }

    public void setTrialVersionFlag(Boolean trialVersionFlag) {
        this.trialVersionFlag = trialVersionFlag;
    }

    public String getWechatMiniApp() {
        return wechatMiniApp;
    }

    public void setWechatMiniApp(String wechatMiniApp) {
        this.wechatMiniApp = wechatMiniApp;
    }

    public WechatMiniAppSetting getWechatMiniAppSetting() {
        if (wechatMiniAppSetting == null && StringUtils.isNotBlank(wechatMiniApp)) {
            wechatMiniAppSetting = JSON.parseObject(wechatMiniApp, WechatMiniAppSetting.class);
        }
        return wechatMiniAppSetting;
    }

    public void setWechatMiniAppSetting(WechatMiniAppSetting wechatMiniAppSetting) {
        this.wechatMiniAppSetting = wechatMiniAppSetting;
    }

    public SMSSetting getSmsSetting() {
        if (smsSetting == null && StringUtils.isNotBlank(sms)) {
            smsSetting = JSON.parseObject(sms, SMSSetting.class);
        }
        return smsSetting;
    }

    public String getAppMode() {
        return appMode;
    }

    public void setAppMode(String appMode) {
        this.appMode = appMode;
    }

    public EmailSetting getEmailSetting() {
        if (emailSetting == null && StringUtils.isNotBlank(email)) {
            emailSetting = JSON.parseObject(email, EmailSetting.class);
        }
        return emailSetting;
    }

    public CloudStorageSetting getCloudStorageSetting() {
        if (cloudStorageSetting == null && StringUtils.isNotBlank(cloudStorage)) {
            cloudStorageSetting = JSON.parseObject(cloudStorage, CloudStorageSetting.class);
        }
        return cloudStorageSetting;
    }

    public DingTalkSetting getDingTalkSetting() {
        if (dingTalkSetting == null && StringUtils.isNotBlank(dingTalk)) {
            dingTalkSetting = JsonHelper.readJsonValue(dingTalk, DingTalkSetting.class);
        }
        return dingTalkSetting;
    }

    public void setDingTalkSetting(DingTalkSetting dingTalkSetting) {
        this.dingTalkSetting = dingTalkSetting;
    }

    public WxWorkSetting getWxWorkSetting() {
        if (wxWorkSetting == null && StringUtils.isNotBlank(wxWork)) {
            wxWorkSetting = JsonHelper.readJsonValue(wxWork, WxWorkSetting.class);
        }
        return wxWorkSetting;
    }

    public void setWxWorkSetting(WxWorkSetting wxWorkSetting) {
        this.wxWorkSetting = wxWorkSetting;
    }

    public String getOfflineSign() {
        return offlineSign;
    }

    public void setOfflineSign(String offlineSign) {
        this.offlineSign = offlineSign;
    }

    public LicenseInfo getLicenseInfo() {
        return licenseInfo;
    }

    public void setLicenseInfo(LicenseInfo licenseInfo) {
        this.licenseInfo = licenseInfo;
    }

    public String getTodoTaskCorn() {
        return todoTaskCorn;
    }

    public void setTodoTaskCorn(String todoTaskCorn) {
        this.todoTaskCorn = todoTaskCorn;
    }
}
