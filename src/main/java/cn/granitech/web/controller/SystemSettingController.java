package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.autoconfig.DatabaseConfig;
import cn.granitech.business.service.PluginService;
import cn.granitech.business.service.SystemService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.JsonHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.persistence.license.LicenseInfo;
import cn.granitech.web.enumration.ProductTypeEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.RegisterLicense;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.application.SystemSetting;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统配置类
 *
 * @Author lg
 * @Date 2023/9/20 15:07
 * @Description:
 */
@RestController
@RequestMapping("/setting")
public class SystemSettingController {


    @Resource
    SystemSetting setting;

    @Resource
    SystemService systemSettingService;

    @Resource
    PluginService pluginService;

    @Resource
    DatabaseConfig databaseConfig;


    /**
     * 可公开的系统配置
     */
    private final String[] publicSetting = {"trialVersionFlag","appName","pageFooter","logo","logoWhite","themeColor","watermark","appTitle","appSubtitle","appIntro","version","appMode","homeURL","mobilePhoneLogin","approvalModifiableEntity","mobileTableStyleType","mobileTableButtonIsShow","mobileStagingStyleType","mobileStagingIconBgc","verificationCodeLogin","developSqlVersion","layoutConfig","fileOnlinePreviewPath"
            ,"pcLoginPicture","mobileLoginPicture","openJobPosition","detailTabsPosition"};

    /**
     * 获取授权信息
     *
     * @return
     */
    @GetMapping("/getLicenseInfo")
    public ResponseBean<LicenseInfo> getLicenseInfo() {
        return ResponseHelper.ok(systemSettingService.getLicenseInfo());
    }

    /**
     * 注册授权信息
     *
     * @return
     */
    @PostMapping("/registerLicense")
    public ResponseBean<LicenseInfo> registerLicense(@RequestBody RegisterLicense registerLicense) {
        if (setting.getTrialVersionFlag()) {
            throw new ServiceException("当前为演示版本，功能暂不开放！");
        }
        return ResponseHelper.ok(systemSettingService.registerLicense(registerLicense));
    }

    /**
     * 查询系统配置
     *
     * @return
     */
    @RequestMapping("/info")
    @SystemRight(SystemRightEnum.SYSTEM_SETTING_MANAGE)
    public ResponseBean<SystemSetting> info() {
        return ResponseHelper.ok(setting);
    }

    /**
     * 修改用户系统配置文件
     *
     * @return
     */
    @RequestMapping(value = "/updateSysSetting")
    @SystemRight(SystemRightEnum.SYSTEM_SETTING_MANAGE)
    public ResponseBean updateSysSetting(@RequestBody SystemSetting systemSetting) {
        if (setting.getTrialVersionFlag()) {
            throw new ServiceException("当前为演示版本，功能暂不开放！");
        }
        systemSettingService.updateSysSetting(systemSetting);
        return ResponseHelper.ok();
    }

    /**
     * 查询公开系统配置
     *
     * @return
     */
    @RequestMapping("/queryPublicSetting")
    public ResponseBean<Map<String, Object>> queryPublicSetting() {
        Map<String, Object> map = JsonHelper.writeObjectAsMap(setting);
        Map<String, Object> resultMap = new HashMap<>();
        for (String key : publicSetting) {
            resultMap.put(key,map.get(key));
        }
        resultMap.put("wechatMiniAppOpen",setting.getWechatMiniAppSetting() != null && setting.getWechatMiniAppSetting().getOpenStatus());
        resultMap.put("pluginIdList", pluginService.getPluginInfo());
        resultMap.put("productType", ProductTypeEnum.getCurrentType());
//        resultMap.put("dataBaseType", databaseConfig.getDataBaseType().getName());
        return ResponseHelper.ok(resultMap);
    }

    /**
     * 更新系统配置
     *
     * @return
     */
    @RequestMapping("/loadSystemSetting")
    @SystemRight(SystemRightEnum.SYSTEM_SETTING_MANAGE)
    public ResponseBean loadSystemSetting() {
        systemSettingService.loadSystemSetting();
        return ResponseHelper.ok();
    }


}
