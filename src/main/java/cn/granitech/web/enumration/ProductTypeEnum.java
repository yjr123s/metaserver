package cn.granitech.web.enumration;

import cn.granitech.util.I18nHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.web.pojo.application.DingTalkSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.application.WxWorkSetting;

import java.util.HashMap;
import java.util.Map;

/**
 * 产品类型
 *
 * @Author KanXiangGui
 * @Date 2023/12/12
 * @Description
 */
public enum ProductTypeEnum {

    FREE(1, "免费版"),
    STANDARD(2, "标准版"),
    PROFESSIONAL(3, "专业版"),
    ENTERPRISE(4, "企业版"),
    ULTIMATE(5, "旗舰版");

    private final int value;
    private final String displayName;

    ProductTypeEnum(int value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public int getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }

    // 静态方法，通过字符串获取枚举常量
    public static ProductTypeEnum getTypeByName(String productName) {
        for (ProductTypeEnum type : ProductTypeEnum.values()) {
            if (type.displayName.equalsIgnoreCase(productName)) {
                return type;
            }
        }
        throw new IllegalArgumentException("No constant with display name " + productName + " found");
    }

    /**
     * 冲洗低版本数据
     */
    public void cleanLowProductInfo(SystemSetting systemSetting){
        //免费版、标准版
        if (this.equals(ProductTypeEnum.FREE)||this.equals(ProductTypeEnum.STANDARD)){
            //钉钉
            systemSetting.setDingTalk(null);
            DingTalkSetting dingTalkSetting=new DingTalkSetting();
            dingTalkSetting.setOpenStatus(false);
            systemSetting.setDingTalkSetting(dingTalkSetting);
            //企业微信
            systemSetting.setWxWork(null);
            WxWorkSetting workSetting=new WxWorkSetting();
            workSetting.setOpenStatus(false);
            systemSetting.setWxWorkSetting(workSetting);
        }
    }

    /**
     * 获取当前系统版本
     */
    public static Map<String, Object>  getCurrentType() {
        SystemSetting systemSetting = SpringHelper.getBean(SystemSetting.class);
        ProductTypeEnum productTypeEnum = getTypeByName(systemSetting.getLicenseInfo().getProductType());
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("value", productTypeEnum.value);
        resultMap.put("displayName", I18nHelper.getMessage(productTypeEnum.getDisplayName()));
        return resultMap;
    }

}
