package cn.granitech.util;

import cn.granitech.autoconfig.JsonMessageSource;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import com.alibaba.fastjson2.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 国际化工具类
 */
public class I18nHelper {

    private final static String DEFAULT_LANGUAGE = "zh-CN";

    private static final Logger log = LoggerFactory.getLogger(I18nHelper.class);

    private final static JsonMessageSource jsonMessageSource = SpringHelper.getBean(JsonMessageSource.class);

    private final static CallerContext callerContext = SpringHelper.getBean(CallerContext.class);

    private final static Map<String, Map<String, String>> metadataRSMappingMap = new LinkedHashMap<>();
    private final static Map<String, Map<String, String>> navmenuRSMappingMap = new LinkedHashMap<>();

    private static final String ZH_METADATA_RS_PATH =  "i18n/metadata.zh-CN.json";
    private static final String ZH_NAVMENU_RS_PATH =  "i18n/navmenu.zh-CN.json";
    
    private static final String EN_NAVMENU_RS_PATH =  "i18n/navmenu.en-US.json";
    private static final String EN_METADATA_RS_PATH =  "i18n/metadata.en-US.json";
    
    static {
        initMetadataResourceString();
        initNavMenuResourceString();
    }
    
    public static String getMessage(String message) {
        String localeStr = callerContext.getLanguage();
        if (StringUtils.isBlank(localeStr) || localeStr.equals(DEFAULT_LANGUAGE.toLowerCase())) {
            return message;
        }
        return jsonMessageSource.getMessage(message, new Locale(localeStr));
    }

    public static void setLanguage(String language) {
        if (StringUtils.isNotBlank(language)) {
            callerContext.setLanguage(language);
        }
    }

    private static void initMetadataResourceString() {
        Resource metadataRS = ResourceHelper.getResource(ZH_METADATA_RS_PATH);
        try {
            Map<String, String> enRSMap = JSON.parseObject(metadataRS.getInputStream(), LinkedHashMap.class);
            metadataRSMappingMap.put("zh-cn", enRSMap);
        } catch (IOException e) {
            System.out.println("未找到元数据多语言资源");
        }
        
        metadataRS = ResourceHelper.getResource(EN_METADATA_RS_PATH);
        try {
            Map<String, String> enRSMap = JSON.parseObject(metadataRS.getInputStream(), LinkedHashMap.class);
            metadataRSMappingMap.put("en-us", enRSMap);
        } catch (IOException e) {
            System.out.println("未找到元数据多语言资源");
        }
    }

    private static void initNavMenuResourceString() {
        Resource navMenuRS = ResourceHelper.getResource(ZH_NAVMENU_RS_PATH);
        try {
            Map<String, String> enNMMap = JSON.parseObject(navMenuRS.getInputStream(), LinkedHashMap.class);
            navmenuRSMappingMap.put("zh-cn", enNMMap);
        } catch (IOException e) {
            System.out.println("未找到菜单导航多语言资源");
        }
        
        navMenuRS = ResourceHelper.getResource(EN_NAVMENU_RS_PATH);
        try {
            Map<String, String> enNMMap = JSON.parseObject(navMenuRS.getInputStream(), LinkedHashMap.class);
            navmenuRSMappingMap.put("en-us", enNMMap);
        } catch (IOException e) {
            System.out.println("未找到导航多语言资源");
        }
    }
    
    public static boolean hasMetadataRS(String language) {
//        return true;
        
        return  metadataRSMappingMap.containsKey(language);
    }

    public static boolean hasNavMenuRS(String language) {
//        return true;

        return  navmenuRSMappingMap.containsKey(language);
    }
    
    public static String getFieldLabel(String language, Field field) {
//        Map<String, String> curRSMap = metadataRSMappingMap.get("en-US");
//        return curRSMap.get(field.getOwner().getName() + "." + field.getName());
        
        if (metadataRSMappingMap.containsKey(language)) {
            Map<String, String> curRSMap = metadataRSMappingMap.get(language);
            return curRSMap.get(field.getOwner().getName() + "." + field.getName());
        }

        return null;
    }
    
    public static Map<String, String> getResourceMap(String language, Entity entity) {
        Map<String, String> resultMap = new HashMap<String, String>();
        entity.getFieldSet().forEach(field -> {
            String rsLabel = getFieldLabel(language, field);
            if (StringUtils.isNotBlank(rsLabel)) {
                resultMap.put(field.getName(), rsLabel);
            }
        });
        
        entity.getDetailEntitySet().forEach(detailEntity -> {
            detailEntity.getFieldSet().forEach(df -> {
                String rsLabel = getFieldLabel(language, df);
                if (StringUtils.isNotBlank(rsLabel)) {
                    resultMap.put(detailEntity.getName() + "." + df.getName(), rsLabel);
                }
            });
        });
        
        return resultMap;
    }

    public static String getMenuLabel(String language, String guid, boolean topMenuFlag) {
//        Map<String, String> curNMMap = navmenuRSMappingMap.get("en-US");
//        String menuPrefix = topMenuFlag ? "top." : "menu.";
//        return curNMMap.get(menuPrefix + guid);

        if (metadataRSMappingMap.containsKey(language)) {
            Map<String, String> curNMMap = navmenuRSMappingMap.get(language);
            String menuPrefix = topMenuFlag ? "top." : "menu.";
            return curNMMap.get(menuPrefix + guid);
        }

        return null;
    }
    
}
